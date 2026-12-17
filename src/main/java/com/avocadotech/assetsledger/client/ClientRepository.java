package com.avocadotech.assetsledger.client;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Deactivated clients keep their row: use the DeletedAtIsNull methods for anything that changes a client. */
public interface ClientRepository extends JpaRepository<Client, UUID> {

    boolean existsByLoanOfficerIdAndEmailAndDeletedAtIsNull(UUID loanOfficerId, String email);

    List<Client> findAllByLoanOfficerIdAndDeletedAtIsNull(UUID loanOfficerId);

    List<Client> findAllByLoanOfficerId(UUID loanOfficerId);

    boolean existsById(UUID id);

    Optional<Client> findByIdAndLoanOfficerId(UUID id, UUID loanOfficerId);

    Optional<Client> findByIdAndLoanOfficerIdAndDeletedAtIsNull(UUID id,UUID loanOfficerId);
}
