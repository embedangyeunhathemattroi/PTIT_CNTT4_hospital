package com.controller;

import com.dto.request.AppointmentRequest;
import com.dto.response.AppointmentDTO;
import com.entity.Appointment;
import com.entity.AppointmentStatus;
import com.service.AppointmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/patient/appointments")
    public ResponseEntity<Appointment> create(@RequestBody AppointmentRequest request, Authentication auth) {
        Long patientId = Long.parseLong(auth.getName()); // userId từ JWT
        return ResponseEntity.status(201).body(appointmentService.createAppointment(patientId, request));
    }

    @GetMapping("/patient/appointments")
    public ResponseEntity<Page<AppointmentDTO>> getMyAppointments(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long patientId = Long.parseLong(auth.getName());
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(appointmentService.getMyAppointments(patientId, pageable));
    }

    @PutMapping("/doctor/appointments/{id}/status")
    public ResponseEntity<Appointment> updateStatus(@PathVariable Long id, @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, status));
    }

    // Thêm vào AppointmentController.java
    @GetMapping("/patient/appointments/history")
    public ResponseEntity<Page<AppointmentDTO>> getHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long patientId = Long.parseLong(authentication.getName());
        Pageable pageable = PageRequest.of(page, size, Sort.by("appointmentTime").descending());
        return ResponseEntity.ok(appointmentService.getMyAppointments(patientId, pageable));
    }

    @PutMapping("/doctor/appointments/{id}/approve")
    public ResponseEntity<Appointment> approveAppointment(@PathVariable Long id, Authentication auth) {
        Long doctorId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(appointmentService.approveAppointment(id, doctorId));
    }

    @PutMapping("/doctor/appointments/{id}/reject")
    public ResponseEntity<Appointment> rejectAppointment(@PathVariable Long id,
                                                         @RequestParam String reason,
                                                         Authentication auth) {
        Long doctorId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(appointmentService.rejectAppointment(id, doctorId, reason));
    }

    @PutMapping("/admin/appointments/{id}/status")
    public ResponseEntity<Appointment> updateStatusAdmin(@PathVariable Long id,
                                                         @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, status));
    }
}