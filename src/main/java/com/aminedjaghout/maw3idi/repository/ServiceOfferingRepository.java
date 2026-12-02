package com.aminedjaghout.maw3idi.repository;

import com.aminedjaghout.maw3idi.entity.ServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {

    /** Tenant-scoped lookups only — an id alone is never enough. */
    List<ServiceOffering> findByBusinessIdOrderByNameAsc(Long businessId);

    List<ServiceOffering> findByBusinessIdAndActiveTrueOrderByNameAsc(Long businessId);

    Optional<ServiceOffering> findByIdAndBusinessId(Long id, Long businessId);
}
