package com.JTraderX.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordResponse {
    private boolean status;
    private String message;
    private String session;


}