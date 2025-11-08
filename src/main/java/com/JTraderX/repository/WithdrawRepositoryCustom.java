package com.JTraderX.repository;

import com.JTraderX.domain.WithdrawStatus;
import com.JTraderX.model.Withdraw;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WithdrawRepositoryCustom {
    Page<Withdraw> findAllWithFilters(String search, WithdrawStatus status, Pageable pageable);

}
