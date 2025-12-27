package com.example.demo.repo;

import com.example.demo.entity.ScheduleSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;


public interface ScheduleSlotRepository extends JpaRepository<ScheduleSlot, Long> {

    List<ScheduleSlot> findByDoctorId(Long doctorId);

    @Query("SELECT s FROM ScheduleSlot s WHERE s.doctor.id = :doctorId AND s.date = :date AND s.busy = false")
    List<ScheduleSlot> findFreeByDoctorAndDate(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    @Query("SELECT s FROM ScheduleSlot s WHERE s.doctor.id = :doctorId AND s.date >= :fromDate ORDER BY s.date, s.startTime")
    List<ScheduleSlot> findUpcomingByDoctorId(@Param("doctorId") Long doctorId, @Param("fromDate") LocalDate fromDate);
}

