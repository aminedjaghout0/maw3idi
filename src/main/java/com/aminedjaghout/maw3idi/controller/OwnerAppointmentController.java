package com.aminedjaghout.maw3idi.controller;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.AppointmentResponse;
import com.aminedjaghout.maw3idi.dto.OwnerDtos.UpdateStatusRequest;
import com.aminedjaghout.maw3idi.entity.AppointmentStatus;
import com.aminedjaghout.maw3idi.service.OwnerAppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Owner: appointment inbox — filter by day or status, confirm/cancel. */
@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Owner — appointments")
@SecurityRequirement(name = "bearerAuth")
public class OwnerAppointmentController {

    private final OwnerAppointmentService appointmentService;

    public OwnerAppointmentController(OwnerAppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Operation(summary = "List appointments", description = "Filter by ?date= (one day) or ?status=PENDING|CONFIRMED|CANCELLED.")
    @GetMapping
    public List<AppointmentResponse> list(@RequestParam(required = false) LocalDate date,
                                          @RequestParam(required = false) AppointmentStatus status) {
        return appointmentService.list(date, status);
    }

    @Operation(summary = "Confirm or cancel an appointment")
    @PatchMapping("/{id}/status")
    public AppointmentResponse updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody UpdateStatusRequest request) {
        AppointmentStatus status = AppointmentStatus.valueOf(request.status().toUpperCase());
        return appointmentService.updateStatus(id, status);
    }
}
