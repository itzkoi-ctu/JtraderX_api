package com.JTraderX.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum VerificationType {
    MOBILE,
    EMAIL,
    GOOGLE;


    @JsonCreator
    public static VerificationType fromString(String value) {
        return VerificationType.valueOf(value.toUpperCase());
    }
}
