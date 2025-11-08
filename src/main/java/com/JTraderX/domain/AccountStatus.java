package com.JTraderX.domain;

import java.util.Arrays;

public enum AccountStatus {
    ACTIVE,
    LOCKED;

    public static AccountStatus fromString(String value) {
        if (value==null){

            return null;
        }
        return Arrays.stream(AccountStatus.values())
                .filter(a -> a.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid action: " + value));

    }
}

