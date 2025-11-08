package com.JTraderX.services.wallet;

import com.JTraderX.model.Order;
import com.JTraderX.model.User;
import com.JTraderX.model.Wallet;
import com.JTraderX.request.WalletTransactionRequest;
import com.JTraderX.response.WalletResponse;
import com.JTraderX.response.WalletTransferResponse;
import jakarta.transaction.Transactional;

public interface WalletService {

    WalletResponse getUserWallet (User user);

    Wallet addBalance (Wallet wallet, Long money);

    Wallet findWalletById(Long id) throws Exception;

//    Wallet walletToWalletTransfer(User sender, Wallet receiverWallet, WalletTransactionRequest request) throws Exception;

    @Transactional
    WalletTransferResponse walletToWalletTransfer(User sender, Long receiverWalletId, WalletTransactionRequest request) throws Exception;

    Wallet payOrderPayment(Order order, User sender) throws Exception;

     Wallet findWalletByUser(User user);
}
