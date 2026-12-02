package com.aminedjaghout.maw3idi.controller;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.OwnerProfileResponse;
import com.aminedjaghout.maw3idi.dto.OwnerDtos.UpdateProfileRequest;
import com.aminedjaghout.maw3idi.service.OwnerProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** Owner: view & update their business profile. */
@RestController
@RequestMapping("/api/me")
@Tag(name = "Owner — profile")
@SecurityRequirement(name = "bearerAuth")
public class OwnerProfileController {

    private final OwnerProfileService profileService;

    public OwnerProfileController(OwnerProfileService profileService) {
        this.profileService = profileService;
    }

    @Operation(summary = "My business profile")
    @GetMapping
    public OwnerProfileResponse me() {
        return profileService.get();
    }

    @Operation(summary = "Update my business profile")
    @PutMapping
    public OwnerProfileResponse update(@Valid @RequestBody UpdateProfileRequest request) {
        return profileService.update(request);
    }
}
