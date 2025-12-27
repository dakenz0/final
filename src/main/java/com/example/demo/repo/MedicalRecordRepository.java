package com.example.demo.repo;

import com.example.demo.entity.MedicalRecord;
import com.example.demo.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    List<MedicalRecord> findByPatientId(Long patientId);

    List<MedicalRecord> findByPatientOrderByVisitDateDesc(Patient patient);

    List<MedicalRecord> findByDoctorId(Long doctorId);
}

