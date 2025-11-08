package com.JTraderX.model;

import com.JTraderX.domain.WithdrawStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "withdraw")
public class Withdraw {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private WithdrawStatus status = WithdrawStatus.PENDING;

    private BigDecimal amount;

    @ManyToOne
    private User user;

    @ManyToOne
    private Wallet wallet;

    private String stripeTransferId; //

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;
}

