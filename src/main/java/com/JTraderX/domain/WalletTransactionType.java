package com.JTraderX.domain;

public enum WalletTransactionType {

    WITHDRAW,
    WALLET_TRANSFER,
    ADD_MONEY,
    BUY_ASSET,
    SELL_ASSET;

    public static WalletTransactionType fromString(String value) {
        if (value == null) return null;
        return WalletTransactionType.valueOf(value.toUpperCase());
    }

}
