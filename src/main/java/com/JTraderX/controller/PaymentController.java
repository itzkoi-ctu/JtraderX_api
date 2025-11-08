package com.JTraderX.controller;


import com.JTraderX.domain.PaymentMethod;
import com.JTraderX.model.PaymentOrder;
import com.JTraderX.model.User;
import com.JTraderX.response.PaymentResponse;
import com.JTraderX.services.order.OrderService;
import com.JTraderX.services.payment.PaymentService;
import com.JTraderX.services.user.UserService;
import com.JTraderX.services.wallet.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.prefix}/payment")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private WalletService walletService;

    @Autowired
    private OrderService orderService;
    @PostMapping("/method/{paymentMethod}/amount/{amount}")
    public ResponseEntity<PaymentResponse> paymentHandler(
            @PathVariable PaymentMethod paymentMethod,
            @PathVariable Long amount,
            @RequestHeader("Authorization") String jwtToken
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwtToken);
        PaymentOrder paymentOrder = paymentService.createPaymentOrder(user, amount, paymentMethod);

        PaymentResponse paymentResponse = paymentService.createPaymentLink(user, amount, paymentOrder.getId(), paymentMethod);
        return new ResponseEntity<>(paymentResponse, HttpStatus.CREATED);
    }





}
