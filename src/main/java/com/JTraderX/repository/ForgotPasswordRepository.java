package com.JTraderX.repository;

import com.JTraderX.model.ForgotPasswordToken;
import com.JTraderX.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ForgotPasswordRepository extends JpaRepository<ForgotPasswordToken, UUID> {

    @Query("SELECT t FROM ForgotPasswordToken t WHERE t.user.id = :userId")
    Optional<ForgotPasswordToken> findByUserId(String userId);

    void deleteByUser(User user);

}