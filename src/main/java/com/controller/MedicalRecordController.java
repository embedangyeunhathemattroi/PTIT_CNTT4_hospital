package com.controller;

import com.entity.MedicalRecord;
import com.service.MedicalRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/doctor/records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @PostMapping("/upload")
    public ResponseEntity<MedicalRecord> uploadMedicalRecord(
            @RequestParam Long patientId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String description,
            Authentication authentication) {

        Long doctorId = Long.parseLong(authentication.getName());

        try {
            MedicalRecord record = medicalRecordService.uploadRecord(
                    patientId, doctorId, file, description);
            return ResponseEntity.status(201).body(record);
        } catch (IOException e) {
            throw new RuntimeException("Upload file thất bại: " + e.getMessage());
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicalRecord>> getPatientRecords(@PathVariable Long patientId) {
        return ResponseEntity.ok(medicalRecordService.getPatientRecords(patientId));
    }
}