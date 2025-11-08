package com.JTraderX.request;

import lombok.Getter;
import lombok.Setter;

@Getter

public class PaymentDetailRequest {
    private String accountNumber;
    private String accountHolderName;
    private String bankName;
    private String ifsc;
}
