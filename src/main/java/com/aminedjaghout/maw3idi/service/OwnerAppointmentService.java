package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.AppointmentResponse;
import com.aminedjaghout.maw3idi.entity.Appointment;
import com.aminedjaghout.maw3idi.entity.AppointmentStatus;
import com.aminedjaghout.maw3idi.entity.ServiceOffering;
import com.aminedjaghout.maw3idi.exception.ResourceNotFoundException;
import com.aminedjaghout.maw3idi.repository.AppointmentRepository;
import com.aminedjaghout.maw3idi.repository.ServiceOfferingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * The owner's appointment management: filtered lists and status
 * transitions. Cancelled appointments free their slot automatically
 * (they are excluded from overlap checks by the repository query).
 */
@Service
public class OwnerAppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceOfferingRepository serviceRepository;
    private final CurrentUserService currentUser;

    public OwnerAppointmentService(AppointmentRepository appointmentRepository,
                                   ServiceOfferingRepository serviceRepository,
                                   CurrentUserService currentUser) {
        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> list(LocalDate date, AppointmentStatus status) {
        Long businessId = currentUser.requireBusinessId();
        List<Appointment> appointments;
        if (date != null) {
            appointments = appointmentRepository
                    .findByBusinessIdAndDateOrderByStartTimeAsc(businessId, date);
        } else if (status != null) {
            appointments = appointmentRepository
                    .findByBusinessIdAndStatusOrderByDateDescStartTimeAsc(businessId, status);
        } else {
            appointments = appointmentRepository
                    .findByBusinessIdOrderByDateDescStartTimeAsc(businessId);
        }
        return appointments.stream().map(this::toResponse).toList();
    }

    /** Confirm or cancel — the only two transitions owners perform. */
    @Transactional
    public AppointmentResponse updateStatus(Long id, AppointmentStatus newStatus) {
        Long businessId = currentUser.requireBusinessId();
        Appointment appointment = appointmentRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found."));

        AppointmentStatus current = appointment.getStatus();
        if (current == AppointmentStatus.CANCELLED && newStatus != AppointmentStatus.CANCELLED) {
            throw new IllegalArgumentException("A cancelled appointment cannot be re-activated.");
        }
        appointment.setStatus(newStatus);
        return toResponse(appointmentRepository.save(appointment));
    }

    private AppointmentResponse toResponse(Appointment a) {
        ServiceOffering service = serviceRepository.findById(a.getService().getId()).orElseThrow();
        return new AppointmentResponse(
                a.getId(), service.getId(), service.getName(), service.getDurationMinutes(),
                a.getClientName(), a.getClientPhone(), a.getClientEmail(),
                a.getDate(), a.getStartTime(), a.getEndTime(), a.getStatus().name(), a.getNotes());
    }
}
