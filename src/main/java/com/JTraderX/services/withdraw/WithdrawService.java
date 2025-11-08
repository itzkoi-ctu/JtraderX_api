package com.JTraderX.services.withdraw;

import com.JTraderX.domain.WithdrawStatus;
import com.JTraderX.model.User;
import com.JTraderX.model.Withdraw;
import com.stripe.exception.StripeException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface WithdrawService {



    Withdraw requestWithdraw(BigDecimal amount, User  user);

    Withdraw proceedWithWithdraw(Long withdrawId, boolean accept) throws Exception;

    List<Withdraw> getUserWithdrawsHistory(User user);

    Page<Withdraw> getAllWithdrawsRequest(int page, int size, String search, WithdrawStatus withdrawStatus);

    Withdraw getWithdrawById(Long withdrawId);

    String createConnectedAccount(String email) throws StripeException;

    String createStripeTransfer(String connectedAccount, BigDecimal amount) throws StripeException;

    WithdrawStatus checkStripeTransferStatus(String transferId, Long withdrawId) throws StripeException;

    String createOnboardingLink(String accountId) throws StripeException;

    String getOrCreateOnboardingLink(User user) throws StripeException;
    @Transactional
    String refreshStripeStatus(User user) throws StripeException;
}
