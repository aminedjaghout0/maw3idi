package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.dto.PublicDtos.AvailabilityResponse;
import com.aminedjaghout.maw3idi.dto.PublicDtos.BookingRequest;
import com.aminedjaghout.maw3idi.dto.PublicDtos.PublicBusinessResponse;
import com.aminedjaghout.maw3idi.dto.PublicDtos.PublicServiceDto;
import com.aminedjaghout.maw3idi.dto.OwnerDtos.AppointmentResponse;
import com.aminedjaghout.maw3idi.entity.Appointment;
import com.aminedjaghout.maw3idi.entity.AppointmentStatus;
import com.aminedjaghout.maw3idi.entity.Business;
import com.aminedjaghout.maw3idi.entity.BusinessHours;
import com.aminedjaghout.maw3idi.entity.ServiceOffering;
import com.aminedjaghout.maw3idi.exception.ResourceNotFoundException;
import com.aminedjaghout.maw3idi.exception.SlotUnavailableException;
import com.aminedjaghout.maw3idi.repository.AppointmentRepository;
import com.aminedjaghout.maw3idi.repository.BusinessHoursRepository;
import com.aminedjaghout.maw3idi.repository.BusinessRepository;
import com.aminedjaghout.maw3idi.repository.ServiceOfferingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Everything a client can do without an account: view a business page,
 * query free slots, and book. Booking is transactional and re-checks
 * the slot inside the transaction, so a client booking an already-taken
 * slot gets a clean 409 instead of a double booking.
 */
@Service
public class PublicBookingService {

    private final BusinessRepository businessRepository;
    private final ServiceOfferingRepository serviceRepository;
    private final BusinessHoursRepository hoursRepository;
    private final AppointmentRepository appointmentRepository;
    private final AvailabilityCalculator availabilityCalculator;
    private final int slotStepMinutes;

    public PublicBookingService(BusinessRepository businessRepository,
                                ServiceOfferingRepository serviceRepository,
                                BusinessHoursRepository hoursRepository,
                                AppointmentRepository appointmentRepository,
                                AvailabilityCalculator availabilityCalculator,
                                @Value("${app.booking.slot-step-minutes}") int slotStepMinutes) {
        this.businessRepository = businessRepository;
        this.serviceRepository = serviceRepository;
        this.hoursRepository = hoursRepository;
        this.appointmentRepository = appointmentRepository;
        this.availabilityCalculator = availabilityCalculator;
        this.slotStepMinutes = slotStepMinutes;
    }

    // --- Business page ----------------------------------------------------

    @Transactional(readOnly = true)
    public PublicBusinessResponse getPublicPage(String slug) {
        Business business = requireBusiness(slug);
        List<PublicServiceDto> services = serviceRepository
                .findByBusinessIdAndActiveTrueOrderByNameAsc(business.getId()).stream()
                .map(s -> new PublicServiceDto(s.getId(), s.getName(), s.getDescription(),
                        s.getDurationMinutes(), s.getPrice()))
                .toList();
        return new PublicBusinessResponse(business.getSlug(), business.getName(),
                business.getDescription(), business.getPhone(), business.getAddress(), services);
    }

    // --- Availability -----------------------------------------------------

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(String slug, Long serviceId, LocalDate date) {
        Business business = requireBusiness(slug);
        ServiceOffering service = requireService(business, serviceId);

        LocalTime open = null;
        LocalTime close = null;
        BusinessHours hours = hoursRepository.findByBusinessId(business.getId()).stream()
                .filter(h -> h.getDayOfWeek() == date.getDayOfWeek())
                .findFirst().orElse(null);
        if (hours != null) {
            open = hours.getOpenTime();
            close = hours.getCloseTime();
        }

        List<AvailabilityCalculator.BookedInterval> booked = appointmentRepository
                .findActiveByBusinessAndDate(business.getId(), date).stream()
                .map(a -> new AvailabilityCalculator.BookedInterval(a.getStartTime(), a.getEndTime()))
                .toList();

        List<LocalTime> slots = availabilityCalculator
                .freeSlots(open, close, service.getDurationMinutes(), slotStepMinutes, booked);
        return new AvailabilityResponse(date, slots);
    }

    // --- Booking ----------------------------------------------------------

    @Transactional
    public AppointmentResponse book(String slug, BookingRequest request) {
        Business business = requireBusiness(slug);
        ServiceOffering service = requireService(business, request.serviceId());

        if (request.date().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot book an appointment in the past.");
        }

        LocalTime start = request.startTime();
        LocalTime end = start.plusMinutes(service.getDurationMinutes());
        // Crossing midnight (close 23:30 + 60-min service) is not bookable.
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Service would end after midnight; pick an earlier slot.");
        }

        // Re-check INSIDE the transaction — this is what prevents double
        // booking when two clients race for the same slot.
        if (appointmentRepository.existsOverlapping(
                business.getId(), request.date(), start, end)) {
            throw new SlotUnavailableException(
                    "The requested time is no longer available. Please choose another slot.");
        }

        Appointment appointment = Appointment.builder()
                .business(business)
                .service(service)
                .clientName(request.clientName().trim())
                .clientPhone(request.clientPhone().trim())
                .clientEmail(request.clientEmail())
                .date(request.date())
                .startTime(start)
                .endTime(end)
                .status(AppointmentStatus.PENDING)
                .notes(request.notes())
                .build();
        return toResponse(appointmentRepository.save(appointment));
    }

    // --- helpers -----------------------------------------------------------

    private Business requireBusiness(String slug) {
        return businessRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("No business found at /" + slug));
    }

    private ServiceOffering requireService(Business business, Long serviceId) {
        return serviceRepository.findByIdAndBusinessId(serviceId, business.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found for this business."));
    }

    private AppointmentResponse toResponse(Appointment a) {
        return new AppointmentResponse(
                a.getId(), a.getService().getId(), a.getService().getName(),
                a.getService().getDurationMinutes(), a.getClientName(), a.getClientPhone(),
                a.getClientEmail(), a.getDate(), a.getStartTime(), a.getEndTime(),
                a.getStatus().name(), a.getNotes());
    }
}
