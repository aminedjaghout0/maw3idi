package com.aminedjaghout.maw3idi.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** DTOs of the public, no-authentication booking API. */
public final class PublicDtos {

    private PublicDtos() { }

    /** Public page of a business: everything a client needs to book. */
    public record PublicBusinessResponse(
            String slug, String name, String description, String phone, String address,
            List<PublicServiceDto> services
    ) { }

    public record PublicServiceDto(Long id, String name, String description,
                                   int durationMinutes, BigDecimal price) { }

    /** Free start times for one service on one date. */
    public record AvailabilityResponse(LocalDate date, List<LocalTime> slots) { }

    /** A client's booking request (no account needed). */
    public record BookingRequest(
            @NotNull Long serviceId,
            @NotNull @FutureOrPresent LocalDate date,
            @NotNull LocalTime startTime,
            @NotBlank @Size(max = 120) String clientName,
            @NotBlank @Size(max = 40) String clientPhone,
            @Email @Size(max = 160) String clientEmail,
            @Size(max = 500) String notes
    ) { }
}
