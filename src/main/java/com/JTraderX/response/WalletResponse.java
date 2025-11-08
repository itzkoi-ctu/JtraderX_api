package com.JTraderX.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
public class WalletResponse {
    private String id;
    private BigDecimal balance;
}
