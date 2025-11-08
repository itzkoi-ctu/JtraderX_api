package com.JTraderX.request;

import com.JTraderX.domain.WalletTransactionType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class WalletTransactionRequest {
    private WalletTransactionType type;

    private String content;

    private BigDecimal amount;

    private String password;

}
