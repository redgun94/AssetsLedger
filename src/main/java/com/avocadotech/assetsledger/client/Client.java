package com.avocadotech.assetsledger.client;

import com.avocadotech.assetsledger.common.address.Address;
import com.avocadotech.assetsledger.loanofficer.LoanOfficer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "clients") // email is unique per loan officer among active clients (partial index in V11)
@Getter
@Setter
@NoArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_officer_id", nullable = false)
    private LoanOfficer loanOfficer;

    @Column(name = "email", nullable = false, unique = false, length = 150)
    private String email;

    @Column(name = "first_name", nullable = false,length = 120)
    private String firstName;

    @Column(name = "last_name",nullable = false, length = 150)
    private String lastName;

    @Column(name = "phone",nullable = false,length = 15)
    private String phone;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Set when the loan officer deactivates the client; null while active. */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /** Only the last 4 digits; the full SSN is never stored. Null for clients created before V12. */
    @Column(name = "ssn_last4", length = 4)
    private String ssnLast4;

    /** Null for clients created before V12. */
    @Embedded
    private Address address;

    @Column(name = "loan_number", length = 50)
    private String loanNumber;

    /** Free text: the lender working on this client's file. */
    @Column(name = "lender", length = 150)
    private String lender;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_status",nullable = false)
    private ServiceStatus serviceStatus;


    public enum ServiceStatus{
        NO_ACTION,LINK_SENT, NEEDS_REVIEW,VERIFIED, LINK_EXPIRED
    }
}
