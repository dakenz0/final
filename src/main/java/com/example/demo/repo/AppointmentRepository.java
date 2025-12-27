package com.example.demo.repo;

import com.example.demo.entity.Appointment;
import com.example.demo.entity.AppointmentStatus;
import com.example.demo.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientId(Long patientId);

    List<Appointment> findBySlotDoctorId(Long doctorId);

    @Query("SELECT a FROM Appointment a WHERE a.patient = :patient ORDER BY a.bookedAt DESC")
    List<Appointment> findByPatientOrderByBookedAtDesc(Patient patient);

    List<Appointment> findBySlotDoctorIdAndStatus(Long doctorId, AppointmentStatus status);
}
