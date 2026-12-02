package com.aminedjaghout.maw3idi.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** DTOs of the JWT-protected owner dashboard API. */
public final class OwnerDtos {

    private OwnerDtos() { }

    // --- Business profile -------------------------------------------------

    public record OwnerProfileResponse(
            Long businessId, String slug, String name, String description, String phone,
            String address, String ownerEmail, String ownerFullName
    ) { }

    public record UpdateProfileRequest(
            @NotBlank @Size(min = 2, max = 120) String name,
            @Size(max = 1000) String description,
            @Size(max = 40) String phone,
            @Size(max = 250) String address
    ) { }

    // --- Services ---------------------------------------------------------

    public record ServiceRequest(
            @NotBlank @Size(min = 2, max = 120) String name,
            @Size(max = 500) String description,
            @NotNull @Min(15) @Max(480) Integer durationMinutes,
            @DecimalMin("0.0") BigDecimal price,
            Boolean active
    ) { }

    public record ServiceResponse(Long id, String name, String description,
                                  int durationMinutes, BigDecimal price, boolean active) { }

    // --- Opening hours ----------------------------------------------------

    /** One weekday's hours; open/close null = closed that day. */
    public record BusinessHoursDto(
            @NotNull DayOfWeek dayOfWeek,
            LocalTime openTime,
            LocalTime closeTime
    ) {
        public boolean isClosed() {
            return openTime == null || closeTime == null;
        }

        public void validate() {
            if (!isClosed() && !closeTime.isAfter(openTime)) {
                throw new IllegalArgumentException(
                        "closeTime must be after openTime for " + dayOfWeek);
            }
        }
    }

    // --- Appointments -----------------------------------------------------

    public record AppointmentResponse(
            Long id, Long serviceId, String serviceName, int durationMinutes,
            String clientName, String clientPhone, String clientEmail,
            LocalDate date, LocalTime startTime, LocalTime endTime,
            String status, String notes
    ) { }

    public record UpdateStatusRequest(@NotNull String status) { }

    // --- Dashboard ---------------------------------------------------------

    public record DashboardSummary(
            long todayAppointments,
            long pendingConfirmations,
            long next7DaysAppointments,
            long activeServices
    ) { }
}
