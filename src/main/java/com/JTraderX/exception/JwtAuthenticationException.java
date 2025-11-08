package com.JTraderX.exception;

public class JwtAuthenticationException extends RuntimeException{
    public JwtAuthenticationException(String message){
        super(message);
    }
}
