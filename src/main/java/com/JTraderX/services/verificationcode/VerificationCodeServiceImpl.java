package com.JTraderX.services.verificationcode;


import com.JTraderX.domain.VerificationType;
import com.JTraderX.model.User;
import com.JTraderX.model.VerificationCode;
import com.JTraderX.repository.VerificationCodeRepository;
import com.JTraderX.utils.OTPUtils;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {

    @Autowired
    private VerificationCodeRepository verificationCodeRepository;


    @Override
    public VerificationCode sendVerificationCode(User user, VerificationType verificationType) {

        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setOtp(OTPUtils.generateOTP());
        verificationCode.setVerificationType(verificationType);
        verificationCode.setUser(user);

        return verificationCodeRepository.save(verificationCode);
    }

    @Override
    public VerificationCode getVerificationCodeById(Long Id) throws Exception {

        Optional<VerificationCode> verificationCode = verificationCodeRepository.findById(Id);
        if(verificationCode.isPresent()){
            return verificationCode.get();
        }
        throw new Exception("Verification code not found!");
    }

    @Override
    public VerificationCode getVerificationCodeByUser(String userId) {
        return verificationCodeRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("User does not have Verification code"));
    }

    @Override
    public void deleteVerificationCode(VerificationCode verificationCode) {
        verificationCodeRepository.delete(verificationCode);
    }

    @Override
    public Optional<VerificationCode> findVerificationCodeByUser(String userId) {
        return verificationCodeRepository.findByUserId(userId);
    }

}
