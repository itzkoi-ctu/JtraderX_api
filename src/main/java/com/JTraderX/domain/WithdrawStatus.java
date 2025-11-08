package com.JTraderX.domain;


import com.fasterxml.jackson.annotation.JsonCreator;

public enum WithdrawStatus {
    PENDING,
    PROCESSING,
    SUCCESS,

    DECLINED, WAITING_VERIFICATION;

    @JsonCreator
    public static WithdrawStatus fromString(String value) {
        return WithdrawStatus.valueOf(value.toUpperCase());
    }
}
