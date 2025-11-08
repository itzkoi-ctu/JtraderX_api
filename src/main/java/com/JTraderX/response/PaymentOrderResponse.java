package com.JTraderX.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class PaymentOrderResponse {
    private Long walletId;
    private BigDecimal newBalance;
}
