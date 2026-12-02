package com.lexpay.api.controller;

import com.lexpay.api.dto.UserDtos.UpdateProfileRequest;
import com.lexpay.api.dto.UserDtos.UserResponse;
import com.lexpay.api.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Profile", description = "The authenticated user's own profile")
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Operation(summary = "Get my profile")
    @GetMapping
    public UserResponse getProfile() {
        return profileService.getProfile();
    }

    @Operation(summary = "Update my profile", description = "Only the supplied fields are changed.")
    @PutMapping
    public UserResponse updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return profileService.updateProfile(request);
    }
}
