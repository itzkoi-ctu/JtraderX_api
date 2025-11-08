package com.JTraderX.response;

import lombok.Data;

@Data
public class TwoFactorEnableResponse {
    private String sessionId;
    private boolean twoFactorAuthEnabled;
}
