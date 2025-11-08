package com.JTraderX.services.twofactorotp;

import com.JTraderX.model.TwoFactorOTP;
import com.JTraderX.model.User;
import com.JTraderX.response.OTPVerificationResponse;

import java.util.Optional;

public interface TwoFactorOTPService {

    TwoFactorOTP createTwoFactorOtp(User user, String otp, String jwt);

    Optional<TwoFactorOTP> findByUser(String userId);

    Optional<TwoFactorOTP> findById(String id);

    boolean verifyTwoFactorOTP(TwoFactorOTP twoFactorOTP, String otp);  // Có thể giữ lại nếu bạn vẫn cần dùng nội bộ

    void delete(TwoFactorOTP twoFactorOTP);

    TwoFactorOTP save(TwoFactorOTP otp);

    OTPVerificationResponse verifyOtp(String sessionId, String inputOtp); // ✅ mới
}

