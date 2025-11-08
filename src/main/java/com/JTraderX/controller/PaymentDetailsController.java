package com.JTraderX.controller;


import com.JTraderX.model.PaymentDetails;
import com.JTraderX.model.User;
import com.JTraderX.request.PaymentDetailRequest;
import com.JTraderX.services.paymentdetail.PaymentDetailsService;
import com.JTraderX.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.prefix}/payment-details")
public class PaymentDetailsController {

    @Autowired
    private UserService userService;

    @Autowired
    private PaymentDetailsService paymentDetailsService;

    @PostMapping()
    public ResponseEntity<PaymentDetails> addPaymentDetails(
            @RequestBody PaymentDetailRequest paymentDetailsRequest,
            @RequestHeader("Authorization") String jwtToken
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwtToken);
        System.out.println("Received payment details: " + paymentDetailsRequest);

        PaymentDetails paymentDetails = paymentDetailsService.addPaymentDetails(
          paymentDetailsRequest.getAccountNumber(),
          paymentDetailsRequest.getAccountHolderName(),
          paymentDetailsRequest.getIfsc(),
          paymentDetailsRequest.getBankName(),
          user
        );

        return new ResponseEntity<>(paymentDetails, HttpStatus.CREATED);
    }

    @GetMapping()
    public ResponseEntity<PaymentDetails> getUserPaymentDetails( @RequestHeader("Authorization") String jwtToken ) throws Exception {
        User user = userService.findUserProfileByJwt(jwtToken);

        PaymentDetails paymentDetails = paymentDetailsService.getUserPaymentDetails(user);

        return new ResponseEntity<>(paymentDetails, HttpStatus.OK);
    }

}
