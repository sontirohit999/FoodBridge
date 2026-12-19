package com.sample.foodbridge.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FoodListingRequest {

    private Long donorOrgId;
    private String title;
    private String category;
    private BigDecimal quantity;
    private String unit;
    private LocalDateTime preparedAt;
    private LocalDateTime expiryAt;
    private String storageNotes;
    private String allergens;
    private String location;
    private String status;
}