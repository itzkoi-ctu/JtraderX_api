package com.JTraderX.repository;

import com.JTraderX.model.TwoFactorOTP;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TwoFactorOTPRepository extends JpaRepository<TwoFactorOTP, String> {
    Optional<TwoFactorOTP> findByUserId(String userId);
}
