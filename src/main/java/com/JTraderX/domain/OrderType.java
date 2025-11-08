package com.JTraderX.domain;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum OrderType {

    BUY,
    SELL;
    @JsonCreator
    public static OrderType fromString(String value) {
        return OrderType.valueOf(value.toUpperCase());
    }
}
