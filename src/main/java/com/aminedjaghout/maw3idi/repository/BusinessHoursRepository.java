package com.aminedjaghout.maw3idi.repository;

import com.aminedjaghout.maw3idi.entity.BusinessHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessHoursRepository extends JpaRepository<BusinessHours, Long> {

    List<BusinessHours> findByBusinessId(Long businessId);
}
