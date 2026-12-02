package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.DashboardSummary;
import com.aminedjaghout.maw3idi.entity.AppointmentStatus;
import com.aminedjaghout.maw3idi.repository.AppointmentRepository;
import com.aminedjaghout.maw3idi.repository.ServiceOfferingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Numbers for the owner's home screen. */
@Service
public class DashboardService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceOfferingRepository serviceRepository;
    private final CurrentUserService currentUser;

    public DashboardService(AppointmentRepository appointmentRepository,
                            ServiceOfferingRepository serviceRepository,
                            CurrentUserService currentUser) {
        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public DashboardSummary summary() {
        Long businessId = currentUser.requireBusinessId();
        LocalDate today = LocalDate.now();
        return new DashboardSummary(
                appointmentRepository.countByBusinessIdAndDate(businessId, today),
                appointmentRepository.countByBusinessIdAndStatus(businessId, AppointmentStatus.PENDING),
                appointmentRepository.countByBusinessIdAndDateBetween(
                        businessId, today, today.plusDays(7)),
                serviceRepository.findByBusinessIdAndActiveTrueOrderByNameAsc(businessId).size());
    }
}
