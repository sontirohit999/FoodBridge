
package com.sample.foodbridge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.sample.foodbridge.dto.PickupRequest;
import com.sample.foodbridge.dto.PickupResponse;
import com.sample.foodbridge.service.PickupService;

@RestController
@RequestMapping("/api/pickups")
public class PickupController {

    private final PickupService pickupService;

    public PickupController(PickupService pickupService) {
        this.pickupService = pickupService;
    }

    // CREATE PICKUP
    @PostMapping
    public PickupResponse savePickup(
            @RequestBody PickupRequest request) {

        return pickupService.savePickup(request);
    }

    // GET ALL PICKUPS
    @GetMapping
    public List<PickupResponse> getAllPickups() {

        return pickupService.getAllPickups();
    }

 // SEND COLLECTION NOTIFICATIONS
    @PostMapping("/{id}/notify-collected")
    public String sendCollectionNotifications(
            @PathVariable Long id) {

        pickupService.sendCollectionNotifications(id);

        return "Collection notifications sent successfully";
    }
    
    // GET PICKUP BY ID
    @GetMapping("/{id}")
    public PickupResponse getPickupById(
            @PathVariable Long id) {

        return pickupService.getPickupById(id);
    }

    // UPDATE PICKUP
    @PutMapping("/{id}")
    public PickupResponse updatePickup(
            @PathVariable Long id,
            @RequestBody PickupRequest request) {

        return pickupService.updatePickup(id, request);
    }

    // MARK PICKUP AS COLLECTED
    @PutMapping("/{id}/collect")
    public PickupResponse markPickupCollected(
            @PathVariable Long id) {

        return pickupService.markPickupCollected(id);
    }

    // DELETE PICKUP
    @DeleteMapping("/{id}")
    public String deletePickup(
            @PathVariable Long id) {

        pickupService.deletePickup(id);

        return "Pickup deleted successfully";
    }
}
