package com.sample.foodbridge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.sample.foodbridge.dto.FoodListingRequest;
import com.sample.foodbridge.dto.FoodListingResponse;
import com.sample.foodbridge.service.FoodListingService;

@RestController
@RequestMapping("/api/listings")
public class FoodListingController {

    private final FoodListingService foodListingService;

    public FoodListingController(FoodListingService foodListingService) {
        this.foodListingService = foodListingService;
    }

    // CREATE
    @PostMapping
    public FoodListingResponse saveFoodListing(
            @RequestBody FoodListingRequest request) {

        return foodListingService.saveFoodListing(request);
    }

    // GET ALL
    @GetMapping
    public List<FoodListingResponse> getAllFoodListings() {

        return foodListingService.getAllFoodListings();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public FoodListingResponse getFoodListingById(@PathVariable Long id) {

        return foodListingService.getFoodListingById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public FoodListingResponse updateFoodListing(
            @PathVariable Long id,
            @RequestBody FoodListingRequest request) {

        return foodListingService.updateFoodListing(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deleteFoodListing(@PathVariable Long id) {

        foodListingService.deleteFoodListing(id);

        return "Food listing deleted successfully";
    }
}