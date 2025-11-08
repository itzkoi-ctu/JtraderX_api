package com.JTraderX.model;


import com.JTraderX.domain.AccountStatus;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;


@Entity
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "user")
public class User {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    String id;
    String fullName;
    @Column(name = "email", unique = true)
    String email;
    String phoneNumber;
    @Column(name = "avatar_url")
    String avatarUrl;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    String password;
    @ToString.Exclude
    @JsonManagedReference
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id")
    )
    Collection<Role> roles = new HashSet<>();
    @Embedded
    TwoFactorAuth twoFactorAuth = new TwoFactorAuth();
    @Column(name = "stripe_account_id")
    String stripeAccountId;
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonManagedReference
    Wallet wallet;
    @Column(name = "account_status")
    AccountStatus accountStatus;

    @Column(name="created_at")
    LocalDateTime createdAt;

    @Column(name = "verified")
    Boolean verified;


}
