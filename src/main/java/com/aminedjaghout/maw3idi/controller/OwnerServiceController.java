package com.aminedjaghout.maw3idi.controller;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.ServiceRequest;
import com.aminedjaghout.maw3idi.dto.OwnerDtos.ServiceResponse;
import com.aminedjaghout.maw3idi.service.OwnerServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Owner: CRUD for bookable services (delete = deactivate, history-safe). */
@RestController
@RequestMapping("/api/services")
@Tag(name = "Owner — services")
@SecurityRequirement(name = "bearerAuth")
public class OwnerServiceController {

    private final OwnerServiceService serviceService;

    public OwnerServiceController(OwnerServiceService serviceService) {
        this.serviceService = serviceService;
    }

    @Operation(summary = "List my services")
    @GetMapping
    public List<ServiceResponse> list() {
        return serviceService.listMine();
    }

    @Operation(summary = "Create a service")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceResponse create(@Valid @RequestBody ServiceRequest request) {
        return serviceService.create(request);
    }

    @Operation(summary = "Update a service")
    @PutMapping("/{id}")
    public ServiceResponse update(@PathVariable Long id,
                                  @Valid @RequestBody ServiceRequest request) {
        return serviceService.update(id, request);
    }

    @Operation(summary = "Deactivate a service (keeps appointment history)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        serviceService.delete(id);
    }
}
