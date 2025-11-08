package com.JTraderX.services.paymentdetail;

import com.JTraderX.model.PaymentDetails;
import com.JTraderX.model.User;

public interface PaymentDetailsService {

    public PaymentDetails addPaymentDetails(String accountNumber,
                                            String accountHolderName,
                                            String ifsc,
                                            String bankName,
                                            User user);

    public PaymentDetails getUserPaymentDetails(User user);

}
