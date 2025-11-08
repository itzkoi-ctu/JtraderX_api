package com.JTraderX.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class WalletTransferResponse {
    private String senderId;
    private String senderName;
    private String receiverId;
    private String receiverName;
    private BigDecimal amount;
    private String content;
    private LocalDateTime date;
    private BigDecimal senderBalanceAfter;
}
