package com.JTraderX.response;

import lombok.Data;

@Data

public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private boolean status;
    private String message;
    private boolean isTwoFactorAuthEnabled;
    private String session;

}
