package com.JTraderX.services.payment;

import com.JTraderX.domain.PaymentMethod;
import com.JTraderX.model.User;
import com.JTraderX.response.PaymentResponse;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StripePaymentStrategy implements PaymentStrategy {

    @Value("${stripe.api.key}")
    private String stripeKey;

    @Override
    public PaymentResponse createPaymentLink(User user, Long amount, Long orderId) throws StripeException {
        Stripe.apiKey = stripeKey;

        SessionCreateParams sessionCreateParams = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:5173/checkout/pre-success/add-money-to-wallet/paymentOrder/" + orderId + "/pay")
                .setCancelUrl("http://localhost:8888/payment/cancel")
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("usd")
                                .setUnitAmount(amount * 100) // Stripe tính theo cent
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName("Top up wallet")
                                        .build())
                                .build())
                        .build())
                .build();

        Session session = Session.create(sessionCreateParams);

        PaymentResponse paymentResponse = new PaymentResponse();
        paymentResponse.setPayment_url(session.getUrl());

        return paymentResponse;
    }

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.STRIPE;
    }
}
