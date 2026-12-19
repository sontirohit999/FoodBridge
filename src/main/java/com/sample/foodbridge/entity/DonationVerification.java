package com.sample.foodbridge.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "donation_verifications")
@Getter
@Setter
@NoArgsConstructor
public class DonationVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "verification_id")
    private Long verificationId;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pickup_id", unique = true, nullable = false)
    private Pickup pickup;

    @Column(name = "donor_confirmed_qty", precision = 10, scale = 2)
    private BigDecimal donorConfirmedQuantity;

    @Column(name = "recipient_confirmed_qty", precision = 10, scale = 2)
    private BigDecimal recipientConfirmedQuantity;

    @Column(name = "proof_url")
    private String proofUrl;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "discrepancy_note")
    private String discrepancyNote;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}