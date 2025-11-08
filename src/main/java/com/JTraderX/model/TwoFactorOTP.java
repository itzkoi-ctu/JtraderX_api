package com.JTraderX.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
public class TwoFactorOTP {

    @Id
    private String id = UUID.randomUUID().toString();  // Sinh UUID làm ID OTP

    private String otp;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @JsonIgnore  // Không gửi thông tin user ra ngoài
    private User user;

    @JsonIgnore
    @Column(length = 512)
    private String jwt; // JWT sinh ra sau khi xác thực password

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private int attempts = 0; // Số lần nhập sai OTP

    private boolean verified = false; // Đánh dấu đã xác thực thành công

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
