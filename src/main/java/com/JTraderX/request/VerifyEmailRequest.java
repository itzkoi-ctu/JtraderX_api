package com.JTraderX.request;

import lombok.Getter;

@Getter
public class VerifyEmailRequest {
    private String userId;
    private String otp;
}
