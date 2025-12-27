package com.example.demo.controller;

import com.example.demo.dto.request.PatientRequestDto;
import com.example.demo.dto.response.PatientResponseDto;
import com.example.demo.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponseDto createMyProfile(@RequestBody PatientRequestDto request,
                                              @AuthenticationPrincipal String userEmail) {
        System.out.println("DEBUG: userEmail from token = " + userEmail);
        if (userEmail == null) {
            System.out.println("ERROR: userEmail is null — token problem or filter not working");
        }
        return patientService.create(request, userEmail);
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponseDto updateMyProfile(@RequestBody PatientRequestDto request,
                                              @AuthenticationPrincipal String userEmail) {
        PatientResponseDto current = patientService.getCurrentPatient(userEmail);
        return patientService.update(current.getId(), request, userEmail);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponseDto getCurrent(@AuthenticationPrincipal String userEmail) {
        return patientService.getCurrentPatient(userEmail);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PatientResponseDto> getAll() {
        return patientService.getAll();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        patientService.delete(id);
    }
}