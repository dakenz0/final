package com.example.demo.controller;

import com.example.demo.dto.request.DoctorRequestDto;
import com.example.demo.dto.response.DoctorResponseDto;
import com.example.demo.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @PostMapping("/admin/create")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponseDto createByAdmin(@RequestBody DoctorRequestDto request, @RequestParam String userEmail) {
        return doctorService.create(request, userEmail);
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponseDto updateMyProfile(@RequestBody DoctorRequestDto request, @AuthenticationPrincipal String userEmail) {
        DoctorResponseDto current = doctorService.getCurrentDoctor(userEmail);
        return doctorService.update(current.getId(), request);
    }

    @GetMapping("/{id}")
    public DoctorResponseDto getById(@PathVariable Long id) {
        return doctorService.getById(id);
    }

    @GetMapping
    public List<DoctorResponseDto> getAll() {
        return doctorService.getAll();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponseDto getCurrent(@AuthenticationPrincipal String userEmail) {
        return doctorService.getCurrentDoctor(userEmail);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        doctorService.delete(id);
    }
}