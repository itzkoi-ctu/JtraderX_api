package com.JTraderX.request;

import com.JTraderX.domain.VerificationType;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class ForgotPasswordTokenRequest {

    @Email
    private String sendTo;

    private VerificationType verificationType;

}
