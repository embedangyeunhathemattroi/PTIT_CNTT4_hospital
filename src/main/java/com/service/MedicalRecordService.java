package com.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.entity.MedicalRecord;
import com.entity.User;
import com.repository.MedicalRecordRepository;
import com.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final Cloudinary cloudinary;
    private final MedicalRecordRepository recordRepository;
    private final UserRepository userRepository;

    public MedicalRecord uploadRecord(
            Long patientId,
            Long doctorId,
            MultipartFile file,
            String description
    ) throws IOException {

        User patient = userRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found: " + patientId));

        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found: " + doctorId));

        Map<?, ?> uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "resource_type", "auto",
                        "folder", "hospital/medical-records"
                )
        );

        String secureUrl = uploadResult.get("secure_url").toString();
        String publicId = uploadResult.get("public_id").toString();

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .doctor(doctor)
                .fileUrl(secureUrl)
                .fileType(file.getContentType())
                .description(description)
                .build();

        return recordRepository.save(record);
    }

    public List<MedicalRecord> getPatientRecords(Long patientId) {
        return recordRepository.findByPatientId(patientId);
    }

    public MedicalRecord getRecordById(Long recordId) {
        return recordRepository.findById(recordId)
                .orElseThrow(() ->
                        new RuntimeException("Medical record not found: " + recordId));
    }

    public void deleteRecord(Long recordId) throws IOException {

        MedicalRecord record = getRecordById(recordId);

        String publicId = extractPublicId(record.getFileUrl());

        if (publicId != null) {
            cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.emptyMap()
            );
        }

        recordRepository.delete(record);
    }

    private String extractPublicId(String url) {
        try {
            String[] parts = url.split("/");
            String fileName = parts[parts.length - 1];

            int dotIndex = fileName.lastIndexOf(".");
            if (dotIndex > 0) {
                fileName = fileName.substring(0, dotIndex);
            }

            return "hospital/medical-records/" + fileName;
        } catch (Exception e) {
            return null;
        }
    }
}