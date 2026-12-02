package com.aminedjaghout.maw3idi.controller;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.AppointmentResponse;
import com.aminedjaghout.maw3idi.dto.PublicDtos.AvailabilityResponse;
import com.aminedjaghout.maw3idi.dto.PublicDtos.BookingRequest;
import com.aminedjaghout.maw3idi.dto.PublicDtos.PublicBusinessResponse;
import com.aminedjaghout.maw3idi.service.PublicBookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * The public booking API — what a business's clients use, with no
 * account. Identified by the business's URL slug.
 */
@RestController
@RequestMapping("/api/public/{slug}")
@Tag(name = "Public booking", description = "No-authentication endpoints used by a business's clients")
public class PublicController {

    private final PublicBookingService bookingService;

    public PublicController(PublicBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Operation(summary = "Business page",
               description = "Public info plus bookable services, e.g. GET /api/public/salon-nour")
    @GetMapping
    public PublicBusinessResponse page(@PathVariable String slug) {
        return bookingService.getPublicPage(slug);
    }

    @Operation(summary = "Free slots",
               description = "Start times where the whole service fits, e.g. GET /api/public/salon-nour/availability?serviceId=1&date=2026-12-10")
    @GetMapping("/availability")
    public AvailabilityResponse availability(@PathVariable String slug,
                                             @RequestParam Long serviceId,
                                             @RequestParam LocalDate date) {
        return bookingService.getAvailability(slug, serviceId, date);
    }

    @Operation(summary = "Book an appointment",
               description = "Creates a PENDING appointment; returns 409 if the slot was just taken.")
    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@PathVariable String slug,
                                    @Valid @RequestBody BookingRequest request) {
        return bookingService.book(slug, request);
    }
}
