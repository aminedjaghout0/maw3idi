package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.ServiceRequest;
import com.aminedjaghout.maw3idi.dto.OwnerDtos.ServiceResponse;
import com.aminedjaghout.maw3idi.entity.Business;
import com.aminedjaghout.maw3idi.entity.ServiceOffering;
import com.aminedjaghout.maw3idi.exception.ResourceNotFoundException;
import com.aminedjaghout.maw3idi.repository.ServiceOfferingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD for the owner's bookable services — always tenant-scoped. */
@Service
public class OwnerServiceService {

    private final ServiceOfferingRepository serviceRepository;
    private final CurrentUserService currentUser;

    public OwnerServiceService(ServiceOfferingRepository serviceRepository,
                               CurrentUserService currentUser) {
        this.serviceRepository = serviceRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> listMine() {
        Long businessId = currentUser.requireBusinessId();
        return serviceRepository.findByBusinessIdOrderByNameAsc(businessId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public ServiceResponse create(ServiceRequest request) {
        Business business = currentUser.requireBusiness();
        ServiceOffering service = ServiceOffering.builder()
                .business(business)
                .name(request.name().trim())
                .description(request.description())
                .durationMinutes(request.durationMinutes())
                .price(request.price())
                .active(request.active() == null || request.active())
                .build();
        return toResponse(serviceRepository.save(service));
    }

    @Transactional
    public ServiceResponse update(Long id, ServiceRequest request) {
        Long businessId = currentUser.requireBusinessId();
        ServiceOffering service = serviceRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found."));
        service.setName(request.name().trim());
        service.setDescription(request.description());
        service.setDurationMinutes(request.durationMinutes());
        service.setPrice(request.price());
        if (request.active() != null) {
            service.setActive(request.active());
        }
        return toResponse(serviceRepository.save(service));
    }

    @Transactional
    public void delete(Long id) {
        Long businessId = currentUser.requireBusinessId();
        ServiceOffering service = serviceRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found."));
        // Past appointments reference the service; deactivate instead of
        // deleting so booking history stays intact.
        service.setActive(false);
        serviceRepository.save(service);
    }

    private ServiceResponse toResponse(ServiceOffering s) {
        return new ServiceResponse(s.getId(), s.getName(), s.getDescription(),
                s.getDurationMinutes(), s.getPrice(), s.isActive());
    }
}
