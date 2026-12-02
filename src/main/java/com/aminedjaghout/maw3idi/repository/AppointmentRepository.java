package com.aminedjaghout.maw3idi.repository;

import com.aminedjaghout.maw3idi.entity.Appointment;
import com.aminedjaghout.maw3idi.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /** All active (non-cancelled) appointments of one business on one day. */
    @Query("""
           SELECT a FROM Appointment a
           WHERE a.business.id = :businessId
             AND a.date = :date
             AND a.status <> com.aminedjaghout.maw3idi.entity.AppointmentStatus.CANCELLED
           """)
    List<Appointment> findActiveByBusinessAndDate(@Param("businessId") Long businessId,
                                                  @Param("date") LocalDate date);

    /** True when [start, end) overlaps any active appointment that day. */
    @Query("""
           SELECT COUNT(a) > 0 FROM Appointment a
           WHERE a.business.id = :businessId
             AND a.date = :date
             AND a.status <> com.aminedjaghout.maw3idi.entity.AppointmentStatus.CANCELLED
             AND a.startTime < :end
             AND a.endTime > :start
           """)
    boolean existsOverlapping(@Param("businessId") Long businessId,
                              @Param("date") LocalDate date,
                              @Param("start") LocalTime start,
                              @Param("end") LocalTime end);

    List<Appointment> findByBusinessIdAndDateOrderByStartTimeAsc(Long businessId, LocalDate date);

    List<Appointment> findByBusinessIdAndStatusOrderByDateDescStartTimeAsc(Long businessId,
                                                                           AppointmentStatus status);

    List<Appointment> findByBusinessIdOrderByDateDescStartTimeAsc(Long businessId);

    Optional<Appointment> findByIdAndBusinessId(Long id, Long businessId);

    long countByBusinessIdAndDate(Long businessId, LocalDate date);

    long countByBusinessIdAndStatus(Long businessId, AppointmentStatus status);

    long countByBusinessIdAndDateBetween(Long businessId, LocalDate start, LocalDate end);
}
