package com.JTraderX.repository;


import com.JTraderX.model.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {

     Optional<VerificationCode> findByUserId(String userId);

}
