package com.JTraderX.domain;

import java.util.Arrays;

public enum AuditLogAction {
    LOGIN,
    LOCK_USER,
    UNLOCK_USER,
    TRANSFER,
    TRADE;

    public static AuditLogAction fromString(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }
        return Arrays.stream(AuditLogAction.values())
                .filter(a -> a.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid action: " + value));
    }

}
