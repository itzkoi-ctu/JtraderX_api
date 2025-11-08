package com.JTraderX.services.forgotpassword;


import com.JTraderX.domain.ErrorCode;
import com.JTraderX.domain.VerificationType;
import com.JTraderX.exception.AppException;
import com.JTraderX.model.ForgotPasswordToken;
import com.JTraderX.model.User;
import com.JTraderX.repository.ForgotPasswordRepository;
import com.JTraderX.repository.UserRepository;
import com.JTraderX.request.ForgotPasswordTokenRequest;
import com.JTraderX.response.ForgotPasswordResponse;
import com.JTraderX.services.EmailService;
import com.JTraderX.services.user.UserService;
import com.JTraderX.utils.OTPUtils;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class ForgotPasswordImpl implements ForgotPasswordService{

    @Autowired
    private ForgotPasswordRepository forgotPasswordRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;
//    @Override
//    public ForgotPasswordToken createToken(User user,
//                                           String id,
//                                           String otp,
//                                           VerificationType verificationType,
//                                           String sendTo) {
//       ForgotPasswordToken forgotPasswordToken = new ForgotPasswordToken();
//       forgotPasswordToken.setUser(user);
//       forgotPasswordToken.setSendTo(sendTo);
//       forgotPasswordToken.setOtp(otp);
//       forgotPasswordToken.setVerificationType(verificationType);
//       forgotPasswordToken.setId(id);
//        System.out.println("Token: " + forgotPasswordToken.getOtp());
//        System.out.println("User ID: " + forgotPasswordToken.getUser().getId());
//
//        return forgotPasswordRepository.save(forgotPasswordToken);
//    }
//
//    @Override
//    public ForgotPasswordToken findById(String id) {
//        Optional<ForgotPasswordToken> forgotPasswordToken = forgotPasswordRepository.findById(id);
//
//        return forgotPasswordToken.orElse(null);
//    }
//
//    @Override
//    public ForgotPasswordToken findByUser(String userId) {
//        return forgotPasswordRepository.findByUserId(userId);
//    }
//
//    @Override
//    public void deleteToken(ForgotPasswordToken forgotPasswordToken) {
//        forgotPasswordRepository.delete(forgotPasswordToken);
//    }
//
//    @Override
//    public AuthResponse sendPasswordResetOtp(ForgotPasswordTokenRequest request) {
//        return null;
//    }
@Override
@Transactional
public ForgotPasswordResponse sendPasswordResetOtp(ForgotPasswordTokenRequest request) throws MessagingException {

    User user = userService.findEntityUserByEmail(request.getSendTo());

    // Tìm token hiện tại (nếu có)
    Optional<ForgotPasswordToken> existingToken = forgotPasswordRepository.findByUserId(user.getId());

    ForgotPasswordToken token;
    if (existingToken.isPresent()) {
        token = existingToken.get();
        token.setUsed(false); // reset trạng thái dùng
    } else {
        token = new ForgotPasswordToken();
        token.setUser(user);
    }

    // Cập nhật thông tin mới
    String otp = OTPUtils.generateOTP();
    token.setOtp(otp);
    token.setVerificationType(request.getVerificationType());
    token.setSendTo(request.getSendTo());
    token.setExpiryDate(LocalDateTime.now().plusMinutes(15));

    // Lưu lại
    forgotPasswordRepository.save(token);

    // Gửi email
    if (request.getVerificationType() == VerificationType.EMAIL) {
        emailService.sendVerificationOtpEmail(user.getEmail(), otp);
    }

    // Trả response
    ForgotPasswordResponse response = new ForgotPasswordResponse();
    response.setSession(token.getId().toString());
    response.setMessage("Forgot password OTP sent successfully!");
    response.setStatus(true);

    return response;
}


    @Transactional
    @Override
    public ForgotPasswordToken createToken(User user, String otp, VerificationType verificationType, String sendTo) {
        ForgotPasswordToken forgotPasswordToken = new ForgotPasswordToken();
        forgotPasswordToken.setUser(user);
        forgotPasswordToken.setOtp(otp);
        forgotPasswordToken.setVerificationType(verificationType);
        forgotPasswordToken.setSendTo(sendTo);
        forgotPasswordToken.setExpiryDate(LocalDateTime.now().plusMinutes(15));
        return forgotPasswordRepository.save(forgotPasswordToken);
    }

    @Override
    public ForgotPasswordToken findById(String id) {
        return forgotPasswordRepository.findById(UUID.fromString(id)).orElse(null);
    }

    @Override
    public Optional<ForgotPasswordToken> findByUser(String userId) {
        return forgotPasswordRepository.findByUserId(userId);
    }

    @Override
    @Transactional
    public void deleteToken(ForgotPasswordToken forgotPasswordToken) {
        forgotPasswordRepository.delete(forgotPasswordToken);
    }



    @Transactional
    @Override
    public ForgotPasswordResponse verifyForgotPasswordToken(String tokenId, String otp, String newPassword) {
        ForgotPasswordToken token = forgotPasswordRepository.findById(UUID.fromString(tokenId))
                .orElseThrow(() -> new AppException(ErrorCode.InvalidTokenId));

        if (token.isUsed()) {
            throw new AppException(ErrorCode.TokenAlreadyUsed);
        }

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new AppException(ErrorCode.TokenHasExpired);
        }

        if (!token.getOtp().equals(otp)) {
            throw new AppException(ErrorCode.InvalidToken);
        }

        // Đánh dấu token là đã sử dụng
        token.setUsed(true);
        forgotPasswordRepository.save(token);
        resetPassword(tokenId,newPassword);

        return new ForgotPasswordResponse(true, "OTP verified successfully!", tokenId);
    }

    private void resetPassword(String tokenId, String newPassword){
        ForgotPasswordToken forgotPasswordToken= forgotPasswordRepository.findById(UUID.fromString(tokenId))
                .orElseThrow(() -> new AppException(ErrorCode.InvalidToken));

        if(!forgotPasswordToken.isUsed()){
            throw new AppException(ErrorCode.TokenNotVerified);
        }

        User user= forgotPasswordToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);



    }


}
