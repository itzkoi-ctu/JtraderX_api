package com.JTraderX.services.payment;

import com.JTraderX.domain.PaymentMethod;
import com.JTraderX.model.User;
import com.JTraderX.response.PaymentResponse;

public interface PaymentStrategy {
    PaymentResponse createPaymentLink(User user, Long amount, Long orderId) throws Exception;

    PaymentMethod getSupportedMethod();
}
