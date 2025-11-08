package com.JTraderX.services.verificationcode;


import com.JTraderX.domain.VerificationType;
import com.JTraderX.model.User;
import com.JTraderX.model.VerificationCode;

import java.util.Optional;

public interface VerificationCodeService {

    VerificationCode sendVerificationCode(User user, VerificationType verificationType);

    VerificationCode getVerificationCodeById(Long Id) throws Exception;

    VerificationCode getVerificationCodeByUser(String userId);



    void deleteVerificationCode(VerificationCode verificationCode);

    Optional<VerificationCode> findVerificationCodeByUser(String id);
}
