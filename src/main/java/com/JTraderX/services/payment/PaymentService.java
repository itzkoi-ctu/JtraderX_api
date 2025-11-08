package com.JTraderX.services.payment;

import com.JTraderX.domain.PaymentMethod;
import com.JTraderX.model.PaymentOrder;
import com.JTraderX.model.User;
import com.JTraderX.response.PaymentOrderResponse;
import com.JTraderX.response.PaymentResponse;
import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;

public interface PaymentService {

     PaymentOrder createPaymentOrder(User user,
                              Long amount,
                              PaymentMethod paymentMethod);

     PaymentOrder getPaymentOrderById(Long orderId) throws Exception;

     PaymentOrderResponse proceedPaymentOrder(User user,Long paymentOrderId) ;

     PaymentResponse createRazorPaymentLink(User user, Long amount) throws RazorpayException;

//     PaymentResponse createPaypalPaymentLink(User user, Long amount);

//     PaymentResponse createStripePaymentLink(User user, Long amount, Long orderId) throws StripeException;


     PaymentResponse createPaymentLink(User user, Long amount, Long orderId, PaymentMethod method) throws Exception;
}
