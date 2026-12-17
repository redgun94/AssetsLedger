package com.avocadotech.assetsledger.client;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Use the DeletedAtIsNull methods for anything the API shows: deactivated clients keep their row. */
public interface ClientRepository extends JpaRepository<Client, UUID> {

    boolean existsByLoanOfficerIdAndEmailAndDeletedAtIsNull(UUID loanOfficerId, String email);

    List<Client> findAllByLoanOfficerIdAndDeletedAtIsNull(UUID loanOfficerId);

    boolean existsById(UUID id);

    Optional<Client> findByIdAndLoanOfficerIdAndDeletedAtIsNull(UUID id,UUID loanOfficerId);
}
