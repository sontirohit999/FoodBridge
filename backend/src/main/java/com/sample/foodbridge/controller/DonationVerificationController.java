
package com.sample.foodbridge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.sample.foodbridge.dto.DonationVerificationRequest;
import com.sample.foodbridge.dto.DonationVerificationResponse;
import com.sample.foodbridge.service.DonationVerificationService;

@RestController
@RequestMapping("/api/verifications")
public class DonationVerificationController {

    private final DonationVerificationService verificationService;

    public DonationVerificationController(
            DonationVerificationService verificationService) {

        this.verificationService = verificationService;
    }

    // CREATE
    @PostMapping
    public DonationVerificationResponse saveVerification(
            @RequestBody DonationVerificationRequest request) {

        return verificationService.saveVerification(request);
    }

    // GET ALL
    @GetMapping
    public List<DonationVerificationResponse> getAllVerifications() {

        return verificationService.getAllVerifications();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public DonationVerificationResponse getVerificationById(
            @PathVariable Long id) {

        return verificationService.getVerificationById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public DonationVerificationResponse updateVerification(
            @PathVariable Long id,
            @RequestBody DonationVerificationRequest request) {

        return verificationService.updateVerification(id, request);
    }

    // VERIFY DONATION
    @PutMapping("/{id}/verify")
    public DonationVerificationResponse verifyDonation(
            @PathVariable Long id) {

        return verificationService.verifyDonation(id);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deleteVerification(@PathVariable Long id) {

        return verificationService.deleteVerification(id);
    }
}
