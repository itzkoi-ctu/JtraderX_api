package com.JTraderX.model;

import com.JTraderX.domain.TransactionType;
import com.JTraderX.domain.WalletTransactionType;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class WalletTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(name = "transfer_id")
    private String transferId;
    @ManyToOne
    private Wallet wallet;
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;
    @Enumerated(EnumType.STRING)
    private WalletTransactionType walletTransactionType;
    private LocalDateTime timestamp;
    private String senderId;
    private String receiverId;
    private String content;
    private double amount;
}
