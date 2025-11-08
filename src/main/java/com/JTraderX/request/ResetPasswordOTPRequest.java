package com.JTraderX.request;


import lombok.Data;

@Data
public class ResetPasswordOTPRequest {

    private String password;

    private String otp;
}
