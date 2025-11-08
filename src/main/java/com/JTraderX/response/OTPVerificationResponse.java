package com.JTraderX.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OTPVerificationResponse {
    private boolean success;
    private String message;
    private String jwt;
    private String email;

    public static OTPVerificationResponse invalidSession() {
        return new OTPVerificationResponse(false, "Invalid OTP session", null, null);
    }

    public static OTPVerificationResponse expired() {
        return new OTPVerificationResponse(false, "OTP expired", null, null);
    }

    public static OTPVerificationResponse incorrect() {
        return new OTPVerificationResponse(false, "Incorrect OTP", null, null);
    }

    public static OTPVerificationResponse success(String jwt, String email) {
        return new OTPVerificationResponse(true, "OTP verified", jwt, email);
    }
}

