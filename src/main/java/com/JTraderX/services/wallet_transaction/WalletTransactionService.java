package com.JTraderX.services.wallet_transaction;

import com.JTraderX.domain.WalletTransactionType;
import com.JTraderX.model.User;
import com.JTraderX.model.WalletTransaction;

import java.util.List;

public interface WalletTransactionService {
    List<WalletTransaction> getWalletTransaction(User user, WalletTransactionType walletTransactionType);
}
