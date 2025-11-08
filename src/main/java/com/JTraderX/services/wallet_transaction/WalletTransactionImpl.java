package com.JTraderX.services.wallet_transaction;

import com.JTraderX.domain.WalletTransactionType;
import com.JTraderX.model.User;
import com.JTraderX.model.Wallet;
import com.JTraderX.model.WalletTransaction;
import com.JTraderX.repository.WalletTransactionRepository;
import com.JTraderX.services.wallet.WalletService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletTransactionImpl implements WalletTransactionService {

    private final WalletTransactionRepository walletTransactionRepository;
    private final WalletService walletService;

    @Override
    public List<WalletTransaction> getWalletTransaction(User user, WalletTransactionType type) {
        Wallet wallet = walletService.findWalletByUser(user);

        if (type != null) {
            return walletTransactionRepository.findByWalletIdAndWalletTransactionType(wallet.getId(), type)
                    .orElseThrow(() -> new EntityNotFoundException("No transaction found for type: " + type));
        } else {
            return walletTransactionRepository.findByWalletId(wallet.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Transaction not found!"));
        }
    }

}
