package com.JTraderX.model;

import com.JTraderX.domain.PaymentMethod;
import com.JTraderX.domain.PaymentOrderStatus;
import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Long amount;

    private PaymentOrderStatus status;

    private PaymentMethod paymentMethod;

    @ManyToOne
    private User user;

}
