package com.sample.foodbridge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sample.foodbridge.dto.ModerationRequest;
import com.sample.foodbridge.dto.ModerationResponse;
import com.sample.foodbridge.service.ModerationService;

@RestController
@RequestMapping("/api/moderation")
public class ModerationController {

    private final ModerationService moderationService;

    public ModerationController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @GetMapping
    public List<ModerationResponse> getAll() {
        return moderationService.getAll();
    }

    @PostMapping
    public ModerationResponse openCase(@RequestBody ModerationRequest request) {
        return moderationService.openCase(request);
    }
}
