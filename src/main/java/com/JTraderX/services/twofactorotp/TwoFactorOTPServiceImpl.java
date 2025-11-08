package com.JTraderX.services.twofactorotp;

import com.JTraderX.model.TwoFactorOTP;
import com.JTraderX.model.User;
import com.JTraderX.repository.TwoFactorOTPRepository;
import com.JTraderX.response.OTPVerificationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class TwoFactorOTPServiceImpl implements TwoFactorOTPService {

    @Autowired
    private TwoFactorOTPRepository twoFactorOTPRepository;

    @Override
    public TwoFactorOTP createTwoFactorOtp(User user, String otp, String jwt) {
        TwoFactorOTP twoFactorOTP = new TwoFactorOTP();
        twoFactorOTP.setId(UUID.randomUUID().toString());
        twoFactorOTP.setOtp(otp);
        twoFactorOTP.setJwt(jwt);
        twoFactorOTP.setUser(user);
        twoFactorOTP.setExpiresAt(LocalDateTime.now().plusMinutes(5)); // OTP 5 phút
        twoFactorOTP.setAttempts(0);
        twoFactorOTP.setVerified(false);
        return twoFactorOTPRepository.save(twoFactorOTP);
    }

    @Override
    public Optional<TwoFactorOTP> findByUser(String userId) {
        return twoFactorOTPRepository.findByUserId(userId);
    }

    @Override
    public Optional<TwoFactorOTP> findById(String id) {
        return twoFactorOTPRepository.findById(id);
    }

    @Override
    public boolean verifyTwoFactorOTP(TwoFactorOTP twoFactorOTP, String otp) {
        return false;
    }

    @Override
    public OTPVerificationResponse verifyOtp(String sessionId, String inputOtp) {
        Optional<TwoFactorOTP> otpSessionOpt = twoFactorOTPRepository.findById(sessionId);

        if (otpSessionOpt.isEmpty()) {
            return OTPVerificationResponse.invalidSession();
        }

        TwoFactorOTP otpSession = otpSessionOpt.get();

        if (otpSession.isExpired()) {
            twoFactorOTPRepository.delete(otpSession);
            return OTPVerificationResponse.expired();
        }

        if (!otpSession.getOtp().equals(inputOtp)) {
            otpSession.setAttempts(otpSession.getAttempts() + 1);
            twoFactorOTPRepository.save(otpSession);
            return OTPVerificationResponse.incorrect();
        }

        otpSession.setVerified(true);
        twoFactorOTPRepository.save(otpSession);
        return OTPVerificationResponse.success(otpSession.getJwt(), otpSession.getUser().getEmail());
    }



    @Override
    public void delete(TwoFactorOTP twoFactorOTP) {
        twoFactorOTPRepository.delete(twoFactorOTP);
    }

    @Override
    public TwoFactorOTP save(TwoFactorOTP otp) {
        return twoFactorOTPRepository.save(otp);
    }
}
