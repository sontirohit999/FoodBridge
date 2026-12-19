
package com.sample.foodbridge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.sample.foodbridge.dto.ReservationRequest;
import com.sample.foodbridge.dto.ReservationResponse;
import com.sample.foodbridge.service.ReservationService;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // CREATE RESERVATION
    @PostMapping
    public ReservationResponse saveReservation(
            @RequestBody ReservationRequest request) {

        return reservationService.saveReservation(request);
    }

    // GET ALL RESERVATIONS
    @GetMapping
    public List<ReservationResponse> getAllReservations() {

        return reservationService.getAllReservations();
    }

    // GET RESERVATION BY ID
    @GetMapping("/{id}")
    public ReservationResponse getReservationById(
            @PathVariable Long id) {

        return reservationService.getReservationById(id);
    }

    // UPDATE RESERVATION
    @PutMapping("/{id}")
    public ReservationResponse updateReservation(
            @PathVariable Long id,
            @RequestBody ReservationRequest request) {

        return reservationService.updateReservation(id, request);
    }

    // APPROVE RESERVATION
    @PutMapping("/{id}/approve")
    public ReservationResponse approveReservation(
            @PathVariable Long id) {

        return reservationService.approveReservation(id);
    }

    // REJECT RESERVATION
    @PutMapping("/{id}/reject")
    public ReservationResponse rejectReservation(
            @PathVariable Long id) {

        return reservationService.rejectReservation(id);
    }

    // CANCEL RESERVATION
    @PutMapping("/{id}/cancel")
    public ReservationResponse cancelReservation(
            @PathVariable Long id) {

        return reservationService.cancelReservation(id);
    }

    // DELETE RESERVATION
    @DeleteMapping("/{id}")
    public String deleteReservation(
            @PathVariable Long id) {

        reservationService.deleteReservation(id);

        return "Reservation deleted successfully";
    }
    
}
