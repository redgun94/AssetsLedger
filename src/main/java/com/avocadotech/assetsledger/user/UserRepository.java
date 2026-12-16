package com.avocadotech.assetsledger.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface  UserRepository extends JpaRepository<User, UUID>{

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByIdAndAccountStatus(UUID id, AccountStatus accountStatus);

    /** True when the account is blocked or the user logged out after the token was issued. */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.id = :id " +
            "AND (u.accountStatus IN :blockedStatuses OR u.tokensValidFrom >= :tokenIssuedAt)")
    boolean isSessionInvalid(UUID id, Collection<AccountStatus> blockedStatuses, Instant tokenIssuedAt);

    @Modifying
    @Query(value = "UPDATE users SET tokens_valid_from = :validFrom WHERE id = :id", nativeQuery = true)
    void invalidateTokens(UUID id, Instant validFrom);

    List<User> findByAccountStatusNot(AccountStatus accountStatus);

}
