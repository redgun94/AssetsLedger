package com.avocadotech.assetsledger.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")

@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "name", nullable = false, length = 64)
    private String name;

    @Column(name = "last_name", nullable = false, length = 150)
    private String lastName;

    @Column(name = "phone",nullable = false, length = 10)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @CreationTimestamp
    @Column(name = "created_at",nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false)
    private  AccountStatus accountStatus ;

    @Column(name = "deleted_email")
    private String deletedEmail;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /**
     * Tokens issued up to this moment are rejected; null if the user never logged out.
     * Only written by UserRepository.invalidateTokens, so saving a stale User cannot undo a logout.
     */
    @Column(name = "tokens_valid_from", insertable = false, updatable = false)
    private Instant tokensValidFrom;


    public enum Role{
        ADMIN,USER
    }



}
