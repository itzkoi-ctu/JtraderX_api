package com.JTraderX.services.payment;

import com.JTraderX.domain.PaymentMethod;
import com.JTraderX.domain.PaymentOrderStatus;
import com.JTraderX.domain.TransactionType;
import com.JTraderX.domain.WalletTransactionType;
import com.JTraderX.model.PaymentOrder;
import com.JTraderX.model.User;
import com.JTraderX.model.Wallet;
import com.JTraderX.model.WalletTransaction;
import com.JTraderX.repository.PaymentOrderRepository;
import com.JTraderX.repository.WalletRepository;
import com.JTraderX.repository.WalletTransactionRepository;
import com.JTraderX.response.PaymentOrderResponse;
import com.JTraderX.response.PaymentResponse;
import com.JTraderX.services.wallet.WalletService;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service

public class PaymentServiceImpl implements PaymentService{

    private final PaymentOrderRepository paymentOrderRepository;
    private final Map<PaymentMethod, PaymentStrategy> strategyMap;
    private final WalletService walletService;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    public PaymentServiceImpl(StripePaymentStrategy stripePaymentStrategy, PaymentOrderRepository paymentOrderRepository, WalletService walletService, WalletRepository walletRepository, WalletTransactionRepository walletTransactionRepository) {
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.strategyMap = new HashMap<>();
        strategyMap.put(PaymentMethod.STRIPE,stripePaymentStrategy);
        this.paymentOrderRepository = paymentOrderRepository;
        this.walletService= walletService;

    }

    @Value( "${stripe.api.key}" )
    private String stripeKey;

    @Value( "${razorpay.api.key}" )
    private String razorpayKey;

    @Value( "${razorpay.api.secret}" )
    private String razorSecretKey;

    @Override
    public PaymentOrder createPaymentOrder(User user, Long amount, PaymentMethod paymentMethod) {
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setUser(user);
        paymentOrder.setAmount(amount);
        paymentOrder.setPaymentMethod(paymentMethod);
        paymentOrder.setStatus(PaymentOrderStatus.PENDING);
        return paymentOrderRepository.save(paymentOrder);
    }

    @Override
    public PaymentOrder getPaymentOrderById(Long orderId) throws Exception {
        return paymentOrderRepository.findById(orderId).orElseThrow(() -> new Exception("Payment order not found!")) ;
    }

    @Override
    @Transactional
    public PaymentOrderResponse proceedPaymentOrder(User user, Long paymentOrderId) {
        PaymentOrder paymentOrder = paymentOrderRepository.findById(paymentOrderId)
                .orElseThrow(() -> new EntityNotFoundException("PaymentOrder not found!"));

        if (!paymentOrder.getUser().getId().equals(user.getId())) {
            throw new SecurityException("You are not authorized to perform this action.");
        }

        if (paymentOrder.getStatus() == PaymentOrderStatus.PENDING) {
            Wallet wallet = walletService.findWalletByUser(user);
            wallet = walletService.addBalance(wallet, paymentOrder.getAmount());



            paymentOrder.setStatus(PaymentOrderStatus.SUCCESS);

            WalletTransaction walletTransaction= new WalletTransaction();
            walletTransaction.setWallet(wallet);
            walletTransaction.setTimestamp(LocalDateTime.now());
            walletTransaction.setWalletTransactionType(WalletTransactionType.ADD_MONEY);
            walletTransaction.setContent("Add money to wallet");
            walletTransaction.setAmount(paymentOrder.getAmount());
            walletTransaction.setTransactionType(TransactionType.IN);
            walletTransactionRepository.save(walletTransaction);

            paymentOrderRepository.save(paymentOrder);

            return new PaymentOrderResponse(wallet.getId(),wallet.getBalance());
        } else {
            throw new IllegalStateException("Payment order is already processed!");
        }
    }


    @Override
    public PaymentResponse createRazorPaymentLink(User user, Long amount) throws RazorpayException {
        Long Amount = amount * 100;

        try {
            //Instance of RazorpayClient
            RazorpayClient razorpayClient = new RazorpayClient(razorpayKey, razorSecretKey);

            //Json object with payment link
            JSONObject paymentLinkRequest = new JSONObject();
            paymentLinkRequest.put("amount", amount);
            paymentLinkRequest.put("current", "INR");

            //Json object with customer details
            JSONObject customer = new JSONObject();
            customer.put("name", user.getFullName());

            customer.put("email", user.getEmail());
            paymentLinkRequest.put("customer", customer);

            //Create a JSON object with notification setting
            JSONObject notification = new JSONObject();
            notification.put("email", true);
            paymentLinkRequest.put("notification", notification);

            //Set reminder setting
            paymentLinkRequest.put("reminder_enabled", true);

            //Callback URL and method
            paymentLinkRequest.put("callback_url", "https://localhost:8888/wallet");
            paymentLinkRequest.put("callback_method", "get");

            //Create the payment link
            PaymentLink paymentLink = razorpayClient.paymentLink.create(paymentLinkRequest);

            String paymentLinkId = paymentLink.get("id");
            String paymentLinkUrl = paymentLink.get("url");

            PaymentResponse paymentResponse = new PaymentResponse();
            paymentResponse.setPayment_url(paymentLinkUrl);

            return paymentResponse;

        }
        catch (RazorpayException e){
            System.out.println("Error creating Razor payment link: " + e.getMessage());
            throw new RazorpayException(e.getMessage());
        }
    }

//    public PaymentResponse createStripePaymentLink(User user, Long amount, Long orderId) throws StripeException {
//        Stripe.apiKey = stripeKey;
//
//        SessionCreateParams sessionCreateParams = SessionCreateParams.builder()
//                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
//                .setMode(SessionCreateParams.Mode.PAYMENT)
//                .setSuccessUrl("http://localhost:8888/api/v1/wallet/order/?orderId=" + orderId +"/pay")
//                .setCancelUrl("http://localhost:8888/payment/cancel")
//                .addLineItem(SessionCreateParams.LineItem.builder()
//                        .setQuantity(1L)
//                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
//                                .setCurrency("usd")
//                                .setUnitAmount(amount * 100)
//                                .setProductData(SessionCreateParams
//                                        .LineItem
//                                        .PriceData
//                                        .ProductData
//                                        .builder()
//                                        .setName("Top up wallet")
//                                        .build()
//                                ).build()
//                        ).build()
//                ).build();
//
//        Session session = Session.create(sessionCreateParams);
//
//        System.out.println("Session _____ " + session);
//
//        PaymentResponse paymentResponse = new PaymentResponse();
//        paymentResponse.setPayment_url(session.getUrl());
//
//        return paymentResponse;
//    }
@Override
public PaymentResponse createPaymentLink(User user, Long amount, Long orderId, PaymentMethod method) throws Exception {
        PaymentStrategy strategy = strategyMap.get(method);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment method: " + method);
        }
        return strategy.createPaymentLink(user, amount, orderId);
    }
}
