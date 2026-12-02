package com.aminedjaghout.maw3idi.controller;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.BusinessHoursDto;
import com.aminedjaghout.maw3idi.service.OwnerHoursService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Owner: opening hours — read the week, replace it atomically. */
@RestController
@RequestMapping("/api/business-hours")
@Tag(name = "Owner — opening hours")
@SecurityRequirement(name = "bearerAuth")
public class OwnerHoursController {

    private final OwnerHoursService hoursService;

    public OwnerHoursController(OwnerHoursService hoursService) {
        this.hoursService = hoursService;
    }

    @Operation(summary = "My opening hours (7 days, null = closed)")
    @GetMapping
    public List<BusinessHoursDto> get() {
        return hoursService.getWeek();
    }

    @Operation(summary = "Replace my opening hours",
               description = "Body: exactly 7 entries Monday..Sunday. Closed days: omit openTime/closeTime.")
    @PutMapping
    public List<BusinessHoursDto> replace(@Valid @RequestBody List<BusinessHoursDto> week) {
        return hoursService.replaceWeek(week);
    }
}
