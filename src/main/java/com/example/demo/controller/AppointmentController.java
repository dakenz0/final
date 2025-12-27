package com.example.demo.controller;

import com.example.demo.dto.request.AppointmentRequestDto;
import com.example.demo.dto.response.AppointmentResponseDto;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.DoctorService;
import com.example.demo.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;

    @PostMapping("/book")
    @PreAuthorize("hasRole('PATIENT')")
    public AppointmentResponseDto book(@RequestBody AppointmentRequestDto request,
                                       @AuthenticationPrincipal String userEmail) {
        Long patientId = patientService.getCurrentPatient(userEmail).getId();
        return appointmentService.book(request, patientId);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('PATIENT')")
    public AppointmentResponseDto cancel(@PathVariable Long id, @AuthenticationPrincipal String userEmail) {
        Long patientId = patientService.getCurrentPatient(userEmail).getId();
        return appointmentService.cancel(id, patientId);
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    public AppointmentResponseDto complete(@PathVariable Long id, @AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        return appointmentService.complete(id, doctorId);
    }

    @GetMapping("/my/patient")
    @PreAuthorize("hasRole('PATIENT')")
    public List<AppointmentResponseDto> getMyAsPatient(@AuthenticationPrincipal String userEmail) {
        Long patientId = patientService.getCurrentPatient(userEmail).getId();
        return appointmentService.getByPatient(patientId);
    }

    @GetMapping("/my/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<AppointmentResponseDto> getMyAsDoctor(@AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        return appointmentService.getByDoctor(doctorId);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        appointmentService.delete(id);
    }
}