package com.JTraderX.domain;

public enum ErrorCode {
    JwtAuthentication(401, "Invalid access token"),
    InsufficientFunds(4001,"Insufficient funds for this transaction!"),

    AssetNotFound(4002,"Asset not found!"),
    InvalidReceiver(4003,"Can not be transferred to yourself!"),
    TransferZeroAmount(4004,"Transaction amount must be greater than 0.1 USD"),

    InvalidPassword(4005, "Invalid password!" ),

    InvalidToken(4006,"Invalid token"),
    InvalidTokenId(4006,"Invalid tokenId"),
    TokenAlreadyUsed(4006,"Token already used"),
    TokenHasExpired(4006,"Token has expired"),
    TokenNotVerified(4006, "Token is not verified" );


    private int code;
    private String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
