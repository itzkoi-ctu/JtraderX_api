package com.JTraderX.services.forgotpassword;


import com.JTraderX.domain.VerificationType;
import com.JTraderX.model.ForgotPasswordToken;
import com.JTraderX.model.User;
import com.JTraderX.request.ForgotPasswordTokenRequest;
import com.JTraderX.response.ForgotPasswordResponse;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

import java.util.Optional;

public interface ForgotPasswordService {

//    ForgotPasswordToken createToken(User user,
//                                    String id,
//                                    String otp,
//                                    VerificationType verificationType,
//                                    String sendTo);

    @Transactional
    ForgotPasswordToken createToken(User user, String otp, VerificationType verificationType, String sendTo);

    ForgotPasswordToken findById(String id);

    Optional<ForgotPasswordToken> findByUser(String userId);

    void deleteToken(ForgotPasswordToken forgotPasswordToken);
    ForgotPasswordResponse sendPasswordResetOtp(ForgotPasswordTokenRequest request) throws MessagingException;

    @Transactional
    ForgotPasswordResponse verifyForgotPasswordToken(String tokenId, String otp, String password);
//    public void resetPassword(String tokenId, String newPassword);

    }
