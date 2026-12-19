package com.sample.foodbridge.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FoodListingResponse {

    private Long listingId;
    private Long donorOrgId;
    private String donorOrgName;
    private String title;
    private String category;
    private BigDecimal quantity;
    private String unit;
    private LocalDateTime preparedAt;
    private LocalDateTime expiryAt;
    private String storageNotes;
    private String allergens;
    private String status;
    private String location;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}