package com.JTraderX.convert;

import com.JTraderX.domain.WithdrawStatus;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class WithdrawStatusConverter implements Converter<String, WithdrawStatus> {
    @Override
    public WithdrawStatus convert(String source) {
        try {
            return WithdrawStatus.valueOf(source.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid WithdrawStatus: " + source);
        }
    }
}

