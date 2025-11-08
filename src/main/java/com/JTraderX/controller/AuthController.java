package com.JTraderX.controller;


import com.JTraderX.request.LoginRequest;
import com.JTraderX.request.OTPVerifyRequest;
import com.JTraderX.request.UserCreationRequest;
import com.JTraderX.request.VerifyEmailRequest;
import com.JTraderX.response.*;
import com.JTraderX.services.auth.AuthService;
import com.JTraderX.services.user.UserService;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("${api.prefix}/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody UserCreationRequest request) {
        return ResponseEntity.ok().body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> authenticateUser(@RequestBody LoginRequest loginRequest, HttpServletResponse response) throws MessagingException {
        return ResponseEntity.ok(authService.login(loginRequest, response));
    }

    @PostMapping("/two-factor/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OTPVerifyRequest request, HttpServletResponse response) {
        return ResponseEntity.ok(authService.verifyOtp(request, response));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshTokenAccess(HttpServletRequest request) {
        Map<String,String> accessToken= new HashMap<>();
        accessToken.put("accessToken", authService.refreshTokenAccess(request));
        return ResponseEntity.ok().body( accessToken);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getUserAuth(@RequestHeader("Authorization") String accessToken) throws Exception {
        return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(), "Get user", userService.findUserProfileByJwt(accessToken)));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody VerifyEmailRequest request) {
        boolean verified = authService.verifyEmail(request.getUserId(), request.getOtp());

        if (verified) {
            return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Email verified successfully", verified));
        } else {
            return ResponseEntity.badRequest().body(new ErrorResponse(HttpStatus.OK.value(), "Invalid verification code or user not found"));
        }
    }
}
