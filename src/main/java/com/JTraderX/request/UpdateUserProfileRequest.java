package com.JTraderX.request;

import com.JTraderX.domain.AccountStatus;
import com.JTraderX.exception.PhoneNumber;
import com.JTraderX.model.TwoFactorAuth;
import com.JTraderX.model.Wallet;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class UpdateUserProfileRequest {
    @Size(min = 1,max = 50)
    @NotNull
    private String fullName;
    @PhoneNumber
    private String phoneNumber;

    private MultipartFile avatarUrl;
}
