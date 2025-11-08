package com.JTraderX.repository;

import com.JTraderX.domain.WalletTransactionType;
import com.JTraderX.model.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
    Optional<List<WalletTransaction>> findByWalletId(Long walletId);
    Optional<List<WalletTransaction>> findByWalletIdAndWalletTransactionType(Long walletId, WalletTransactionType type);


}
