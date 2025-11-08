package com.JTraderX.services.auth;

import com.JTraderX.config.user.ShopUserDetails;
import com.JTraderX.config.user.ShopUserDetailsService;
import com.JTraderX.domain.AccountStatus;
import com.JTraderX.domain.AuditLogAction;
import com.JTraderX.model.TwoFactorOTP;
import com.JTraderX.model.User;
import com.JTraderX.model.VerificationCode;
import com.JTraderX.repository.UserRepository;
import com.JTraderX.request.LoginRequest;
import com.JTraderX.request.OTPVerifyRequest;
import com.JTraderX.request.UserCreationRequest;
import com.JTraderX.response.*;
import com.JTraderX.security.JwtUtils;
import com.JTraderX.services.EmailService;
import com.JTraderX.services.audit_log.AuditLogService;
import com.JTraderX.services.user.UserService;
import com.JTraderX.services.twofactorotp.TwoFactorOTPService;
import com.JTraderX.services.verificationcode.VerificationCodeService;
import com.JTraderX.utils.CookieUtils;
import com.JTraderX.utils.OTPUtils;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final TwoFactorOTPService twoFactorOTPService;
    private final EmailService emailService;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final CookieUtils cookieUtils;
    private final ShopUserDetailsService shopUserDetailsService;
    private final AuditLogService auditLogService;
    private final UserRepository userRepository;
    private final VerificationCodeService verificationCodeService;

    @Value("${auth.token.refreshExpirationInMils}")
    private Long refreshTokenExpirationTime;

    @Override
    public ApiResponse<?> register(UserCreationRequest request) {
        UserResponse userResponse = userService.createUser(request);
        return new ApiResponse<>(HttpStatus.OK.value(), "User created successfully", userResponse);
    }

    @Override
    public ApiResponse<?> login(LoginRequest loginRequest, HttpServletResponse response) throws MessagingException {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        ShopUserDetails userDetails = (ShopUserDetails) authentication.getPrincipal();
        User user = userService.findEntityUserByEmail(loginRequest.getEmail());

        if(user.getAccountStatus()== AccountStatus.LOCKED){
            throw new LockedException("Your account has been locked!");
        }
        if (user.getTwoFactorAuth() != null && user.getTwoFactorAuth().isEnabled()) {
            String otp = OTPUtils.generateOTP();
            String accessToken = jwtUtils.generateAccessTokenForUser(authentication);

            twoFactorOTPService.findByUser(user.getId()).ifPresent(twoFactorOTPService::delete);
            TwoFactorOTP newOtpSession = twoFactorOTPService.createTwoFactorOtp(user, otp, accessToken);

            emailService.sendVerificationOtpEmail(user.getEmail(), otp); // có thể throw MessagingException

            TwoFactorEnableResponse res = new TwoFactorEnableResponse();
            res.setTwoFactorAuthEnabled(true);
            res.setSessionId(newOtpSession.getId());
            return new ApiResponse<>(202, "Two-factor authentication is enabled. Please use OTP to login", res);
        }

        String accessToken = jwtUtils.generateAccessTokenForUser(authentication);
        String refreshToken = jwtUtils.generateRefreshToken(loginRequest.getEmail());
        auditLogService.log(user.getId(), user.getEmail(), AuditLogAction.LOGIN, user.getId(), "Login", "User login successfully",auditLogService.getClientIp());
        cookieUtils.addRefreshTokenCookie(response, refreshToken, refreshTokenExpirationTime);


        return new ApiResponse<>(200, "Login success", Map.of("accessToken", accessToken));
    }


    @Override
    public ApiResponse<?> verifyOtp(OTPVerifyRequest request, HttpServletResponse response) {
        OTPVerificationResponse result = twoFactorOTPService.verifyOtp(request.getSessionId(), request.getOtp());

        if (!result.isSuccess()) {
            int status = switch (result.getMessage()) {
                case "Invalid OTP session" -> 400;
                case "OTP expired" -> 410;
                case "Incorrect OTP" -> 401;
                default -> 500;
            };
            return new ApiResponse<>(status, result.getMessage());
        }

        String refreshToken = jwtUtils.generateRefreshToken(result.getEmail());
        cookieUtils.addRefreshTokenCookie(response, refreshToken, refreshTokenExpirationTime);

        return new ApiResponse<>(200, "OTP verified", Map.of("accessToken", result.getJwt()));
    }

    @Override
    public String refreshTokenAccess(HttpServletRequest request) {
        cookieUtils.logCookies(request);
        String refreshToken = cookieUtils.getRefreshTokenFromCookies(request);
        if (refreshToken != null && jwtUtils.validateToken(refreshToken)) {
            String email = jwtUtils.getUsernameFromToken(refreshToken);
            UserDetails userDetails = shopUserDetailsService.loadUserByUsername(email);
            String accessToken = jwtUtils.generateAccessTokenForUser(
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));

            if (accessToken != null) {
                return accessToken;
            } else {
                throw new BadCredentialsException("Invalid or expired refresh token");
            }
        }
        return "Invalid or expired refresh token";
    }



    @Override
    public boolean verifyEmail(String userId, String otp) {
        try {
            VerificationCode code = verificationCodeService.getVerificationCodeByUser(userId);

            if (code.getOtp().equals(otp)) {
                User user = code.getUser();
                user.setVerified(true);
                userRepository.save(user);

                // Xóa verification code đã dùng
                verificationCodeService.deleteVerificationCode(code);

                return true;
            }
            return false;
        } catch (EntityNotFoundException e) {
            return false;
        }
    }
}
