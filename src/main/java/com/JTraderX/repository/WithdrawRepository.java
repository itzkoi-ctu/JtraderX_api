package com.JTraderX.repository;

import com.JTraderX.domain.WithdrawStatus;
import com.JTraderX.model.Withdraw;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WithdrawRepository extends JpaRepository<Withdraw, Long>, WithdrawRepositoryCustom {

    List<Withdraw> findByUserId(String userId);

    List<Withdraw> findByUserIdAndStatus(String id, WithdrawStatus withdrawStatus);
}
