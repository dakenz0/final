package com.example.demo.controller;

import com.example.demo.dto.request.MedicalRecordRequestDto;
import com.example.demo.dto.response.MedicalRecordResponseDto;
import com.example.demo.service.DoctorService;
import com.example.demo.service.MedicalRecordService;
import com.example.demo.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService recordService;
    private final DoctorService doctorService;
    private final PatientService patientService;

    @PostMapping("/appointment/{appointmentId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public MedicalRecordResponseDto create(@RequestBody MedicalRecordRequestDto request,
                                           @PathVariable Long appointmentId,
                                           @AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        return recordService.create(request, appointmentId, doctorId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public MedicalRecordResponseDto update(@PathVariable Long id, @RequestBody MedicalRecordRequestDto request,
                                           @AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        return recordService.update(id, request, doctorId);
    }

    @GetMapping("/my/patient")
    @PreAuthorize("hasRole('PATIENT')")
    public List<MedicalRecordResponseDto> getMyAsPatient(@AuthenticationPrincipal String userEmail) {
        Long patientId = patientService.getCurrentPatient(userEmail).getId();
        return recordService.getByPatient(patientId);
    }

    @GetMapping("/my/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<MedicalRecordResponseDto> getMyAsDoctor(@AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        return recordService.getByDoctor(doctorId);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        recordService.delete(id, doctorId);
    }
}