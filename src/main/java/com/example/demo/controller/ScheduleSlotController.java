package com.example.demo.controller;

import com.example.demo.dto.request.ScheduleSlotRequestDto;
import com.example.demo.dto.response.ScheduleSlotResponseDto;
import com.example.demo.service.DoctorService;
import com.example.demo.service.ScheduleSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
public class ScheduleSlotController {

    private final ScheduleSlotService slotService;
    private final DoctorService doctorService;

    @PostMapping
    public ScheduleSlotResponseDto create(@RequestBody ScheduleSlotRequestDto request,
                                          @AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        return slotService.create(request, doctorId);
    }

    @PutMapping("/{id}")
    public ScheduleSlotResponseDto update(@PathVariable Long id, @RequestBody ScheduleSlotRequestDto request,
                                          @AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        return slotService.update(id, request, doctorId);
    }

    @GetMapping("/free")
    public List<ScheduleSlotResponseDto> getFree(@RequestParam Long doctorId, @RequestParam LocalDate date) {
        return slotService.getFreeSlots(doctorId, date);
    }

    @GetMapping("/my")
    public List<ScheduleSlotResponseDto> getMy(@AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        return slotService.getAllByDoctor(doctorId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal String userEmail) {
        Long doctorId = doctorService.getCurrentDoctor(userEmail).getId();
        slotService.delete(id, doctorId);
    }
}