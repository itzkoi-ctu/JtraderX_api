package com.JTraderX.services.auth;

import com.JTraderX.request.LoginRequest;
import com.JTraderX.request.OTPVerifyRequest;
import com.JTraderX.request.UserCreationRequest;
import com.JTraderX.response.ApiResponse;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    ApiResponse<?> register(UserCreationRequest request);

    ApiResponse<?> login(LoginRequest loginRequest, HttpServletResponse response) throws MessagingException;

    ApiResponse<?> verifyOtp(OTPVerifyRequest request, HttpServletResponse response);

    String refreshTokenAccess(HttpServletRequest request);

    boolean verifyEmail(String userId, String otp);
}
