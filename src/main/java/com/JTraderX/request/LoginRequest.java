package com.JTraderX.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @Email(message = "Invalid email format.")
    private String email;
    @NotBlank
    private String password;
}
