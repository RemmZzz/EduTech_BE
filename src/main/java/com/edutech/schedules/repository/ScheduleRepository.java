package com.edutech.schedules.repository;

import com.edutech.schedules.domain.Schedule;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("""
     select (count(s) > 0) from Schedule s
     where s.tutorId = :tutorId and s.date = :date
       and ( (s.startTime < :endTime) and (s.endTime > :startTime) )
       and (:excludeId is null or s.id <> :excludeId)
  """)
    boolean existsOverlap(@Param("tutorId") Long tutorId,
                          @Param("date") LocalDate date,
                          @Param("startTime") LocalTime startTime,
                          @Param("endTime") LocalTime endTime,
                          @Param("excludeId") Long excludeId);

    @Query("""
     select s from Schedule s
     where s.tutorId = :tutorId
       and (:includeAll = true or s.available = true)
  """)
    Page<Schedule> findByTutor(@Param("tutorId") Long tutorId,
                               @Param("includeAll") boolean includeAll,
                               Pageable pageable);

    Optional<Schedule> findByIdAndTutorId(Long id, Long tutorId);
}
