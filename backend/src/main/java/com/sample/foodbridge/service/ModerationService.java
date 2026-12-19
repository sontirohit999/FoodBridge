package com.sample.foodbridge.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sample.foodbridge.dto.ModerationRequest;
import com.sample.foodbridge.dto.ModerationResponse;
import com.sample.foodbridge.entity.FoodListing;
import com.sample.foodbridge.entity.ModerationCase;
import com.sample.foodbridge.entity.Organization;
import com.sample.foodbridge.entity.User;
import com.sample.foodbridge.repository.FoodListingRepository;
import com.sample.foodbridge.repository.ModerationCaseRepository;
import com.sample.foodbridge.repository.OrganizationRepository;
import com.sample.foodbridge.repository.UserRepository;

@Service
public class ModerationService {

    private static final Set<String> ISSUE_TYPES = Set.of(
            "BAD_QUALITY",
            "POISONED_FOOD",
            "DIVERTED_FOOD");

    private static final Set<String> ACTIONS = Set.of(
            "FEEDBACK",
            "WARNING",
            "SUSPEND_ACCOUNT",
            "DELETE_ACCOUNT",
            "PULL_LISTING");

    private final ModerationCaseRepository moderationCaseRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final FoodListingRepository foodListingRepository;
    private final UserService userService;

    public ModerationService(
            ModerationCaseRepository moderationCaseRepository,
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            FoodListingRepository foodListingRepository,
            UserService userService) {

        this.moderationCaseRepository = moderationCaseRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.foodListingRepository = foodListingRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<ModerationResponse> getAll() {
        return moderationCaseRepository.findAllWithDetails()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ModerationResponse openCase(ModerationRequest request) {
        String issueType = normalize(request.getIssueType());
        String action = normalize(request.getAction());

        if (!ISSUE_TYPES.contains(issueType)) {
            throw new IllegalArgumentException("Choose a valid safety issue");
        }
        if (!ACTIONS.contains(action)) {
            throw new IllegalArgumentException("Choose a valid admin action");
        }

        User subject = null;
        if (request.getUserId() != null) {
            subject = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            if ("ADMIN".equalsIgnoreCase(subject.getRole())) {
                throw new IllegalArgumentException("Administrator accounts cannot be moderated");
            }
        }

        if ("DIVERTED_FOOD".equals(issueType)) {
            if (subject == null || !"VOLUNTEER".equalsIgnoreCase(subject.getRole())) {
                throw new IllegalArgumentException("Diverted food cases must name a volunteer account");
            }
            if ("FEEDBACK".equals(action) || "PULL_LISTING".equals(action)) {
                throw new IllegalArgumentException("Diverted deliveries require a warning, suspension, or account removal");
            }
        }

        if (("BAD_QUALITY".equals(issueType) || "POISONED_FOOD".equals(issueType))
                && subject != null
                && !"DONOR".equalsIgnoreCase(subject.getRole())) {
            throw new IllegalArgumentException("Food safety cases can only act on a supplier account");
        }

        if (("SUSPEND_ACCOUNT".equals(action) || "DELETE_ACCOUNT".equals(action)) && subject == null) {
            throw new IllegalArgumentException("Select the account to suspend or delete");
        }

        Organization organization = null;
        if (request.getOrganizationId() != null) {
            organization = organizationRepository.findById(request.getOrganizationId())
                    .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
        }

        FoodListing listing = null;
        if (request.getListingId() != null) {
            listing = foodListingRepository.findById(request.getListingId())
                    .orElseThrow(() -> new IllegalArgumentException("Food listing not found"));
            if (organization == null && listing.getDonorOrganization() != null) {
                organization = listing.getDonorOrganization();
            }
        }

        String feedback = request.getFeedback() == null ? "" : request.getFeedback().trim();
        if ("BAD_QUALITY".equals(issueType) && feedback.isBlank()) {
            throw new IllegalArgumentException("Restaurant feedback is required when food quality is bad");
        }
        if ("BAD_QUALITY".equals(issueType) && organization == null) {
            throw new IllegalArgumentException("Select the restaurant this feedback is about");
        }
        if ("POISONED_FOOD".equals(issueType) && listing == null && organization == null) {
            throw new IllegalArgumentException("Poisoned food cases need a listing or a restaurant");
        }
        if ("PULL_LISTING".equals(action) && listing == null) {
            throw new IllegalArgumentException("Select the listing to remove");
        }
        if ("FEEDBACK".equals(action) && !"BAD_QUALITY".equals(issueType)) {
            throw new IllegalArgumentException("Feedback-only action is for bad food quality");
        }

        boolean pullListing = "PULL_LISTING".equals(action)
                || ("POISONED_FOOD".equals(issueType) && listing != null);
        if (pullListing && listing != null) {
            listing.setStatus("UNSAFE");
            foodListingRepository.save(listing);
        }

        if (organization != null
                && ("BAD_QUALITY".equals(issueType) || "POISONED_FOOD".equals(issueType))) {
            organization.setVerificationStatus("FLAGGED");
            organizationRepository.save(organization);
        }

        if ("SUSPEND_ACCOUNT".equals(action) && subject != null) {
            subject.setStatus("SUSPENDED");
            userRepository.save(subject);
        }

        ModerationCase moderationCase = new ModerationCase();
        moderationCase.setIssueType(issueType);
        moderationCase.setAction(action);
        moderationCase.setResolution(resolutionFor(action, pullListing));
        moderationCase.setFeedback(feedback.isBlank() ? null : feedback);
        moderationCase.setNotes(blankToNull(request.getNotes()));

        if (subject != null && !"DELETE_ACCOUNT".equals(action)) {
            moderationCase.setSubjectUser(subject);
        }
        if (subject != null) {
            moderationCase.setSubjectName(subject.getName());
            moderationCase.setSubjectEmail(subject.getEmail());
            moderationCase.setSubjectRole(subject.getRole());
        }
        if (organization != null) {
            moderationCase.setOrganization(organization);
            moderationCase.setOrganizationName(organization.getName());
        }
        if (listing != null) {
            moderationCase.setListing(listing);
            moderationCase.setListingTitle(listing.getTitle());
        }

        ModerationCase saved = moderationCaseRepository.saveAndFlush(moderationCase);

        if ("DELETE_ACCOUNT".equals(action)) {
            userService.deleteUser(subject.getUserId());
        }

        return toResponse(saved);
    }

    private String resolutionFor(String action, boolean pullListing) {
        return switch (action) {
            case "DELETE_ACCOUNT" -> "ACCOUNT_DELETED";
            case "SUSPEND_ACCOUNT" -> "ACCOUNT_SUSPENDED";
            case "PULL_LISTING" -> "LISTING_REMOVED";
            case "FEEDBACK" -> "FEEDBACK_RECORDED";
            default -> pullListing ? "LISTING_REMOVED" : "WARNING_ISSUED";
        };
    }

    private ModerationResponse toResponse(ModerationCase moderationCase) {
        ModerationResponse response = new ModerationResponse();
        response.setCaseId(moderationCase.getCaseId());
        response.setIssueType(moderationCase.getIssueType());
        response.setAction(moderationCase.getAction());
        response.setResolution(moderationCase.getResolution());
        response.setSubjectName(moderationCase.getSubjectName());
        response.setSubjectEmail(moderationCase.getSubjectEmail());
        response.setSubjectRole(moderationCase.getSubjectRole());
        response.setOrganizationName(moderationCase.getOrganizationName());
        response.setListingTitle(moderationCase.getListingTitle());
        response.setFeedback(moderationCase.getFeedback());
        response.setNotes(moderationCase.getNotes());
        response.setCreatedAt(moderationCase.getCreatedAt());

        if (moderationCase.getSubjectUser() != null) {
            response.setUserId(moderationCase.getSubjectUser().getUserId());
        }
        if (moderationCase.getOrganization() != null) {
            response.setOrganizationId(moderationCase.getOrganization().getOrganizationId());
        }
        if (moderationCase.getListing() != null) {
            response.setListingId(moderationCase.getListing().getListingId());
        }
        return response;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
