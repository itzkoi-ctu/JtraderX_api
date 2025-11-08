package com.JTraderX.request;


import lombok.Data;

@Data
public class OTPVerifyRequest {
    private String sessionId;
    private String otp;
}
