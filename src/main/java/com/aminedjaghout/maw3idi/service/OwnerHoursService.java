package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.BusinessHoursDto;
import com.aminedjaghout.maw3idi.entity.Business;
import com.aminedjaghout.maw3idi.entity.BusinessHours;
import com.aminedjaghout.maw3idi.repository.BusinessHoursRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.List;

/** Opening hours management: read the week, replace it in one call. */
@Service
public class OwnerHoursService {

    private final BusinessHoursRepository hoursRepository;
    private final CurrentUserService currentUser;

    public OwnerHoursService(BusinessHoursRepository hoursRepository,
                             CurrentUserService currentUser) {
        this.hoursRepository = hoursRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<BusinessHoursDto> getWeek() {
        Long businessId = currentUser.requireBusinessId();
        return Arrays.stream(DayOfWeek.values())
                .map(day -> hoursRepository.findByBusinessId(businessId).stream()
                        .filter(h -> h.getDayOfWeek() == day).findFirst()
                        .map(h -> new BusinessHoursDto(day, h.getOpenTime(), h.getCloseTime()))
                        .orElseGet(() -> new BusinessHoursDto(day, null, null))) // closed
                .toList();
    }

    /** Replaces the whole week: exactly one row per weekday, validated. */
    @Transactional
    public List<BusinessHoursDto> replaceWeek(List<BusinessHoursDto> week) {
        Business business = currentUser.requireBusiness();
        if (week.size() != DayOfWeek.values().length) {
            throw new IllegalArgumentException("Send exactly 7 entries, one per weekday (Mon..Sun).");
        }
        week.forEach(BusinessHoursDto::validate);

        List<BusinessHours> existing = hoursRepository.findByBusinessId(business.getId());
        hoursRepository.deleteAll(existing);

        List<BusinessHours> saved = week.stream()
                .map(dto -> BusinessHours.builder()
                        .business(business)
                        .dayOfWeek(dto.dayOfWeek())
                        .openTime(dto.isClosed() ? null : dto.openTime())
                        .closeTime(dto.isClosed() ? null : dto.closeTime())
                        .build())
                .toList();
        hoursRepository.saveAll(saved);

        return week; // echo back what was stored
    }
}
