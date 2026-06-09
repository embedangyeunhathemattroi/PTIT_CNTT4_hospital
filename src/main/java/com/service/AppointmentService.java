package com.service;

import com.dto.request.AppointmentRequest;
import com.dto.response.AppointmentDTO;
import com.entity.Appointment;
import com.entity.AppointmentStatus;
import com.entity.User;
import com.repository.AppointmentRepository;
import com.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Appointment createAppointment(Long patientId, AppointmentRequest request) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Kiểm tra trùng lịch
        boolean exists = !appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(
                doctor.getId(),
                request.getAppointmentTime().minusHours(1),
                request.getAppointmentTime().plusHours(1)).isEmpty();

        if (exists) {
            throw new RuntimeException("Bác sĩ đã có lịch trong khung giờ này");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentTime(request.getAppointmentTime())
                .notes(request.getNotes())
                .status(AppointmentStatus.PENDING)
                .build();

        return appointmentRepository.save(appointment);
    }

    public Page<AppointmentDTO> getMyAppointments(Long patientId, Pageable pageable) {
        return appointmentRepository.findByPatientId(patientId, pageable)
                .map(this::convertToDTO);
    }

    public Page<AppointmentDTO> getDoctorAppointments(Long doctorId, Pageable pageable) {
        return appointmentRepository.findByDoctorId(doctorId, pageable)
                .map(this::convertToDTO);
    }

    @Transactional
    public Appointment updateStatus(Long appointmentId, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }

    private AppointmentDTO convertToDTO(Appointment app) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(app.getId());
        dto.setPatientId(app.getPatient().getId());
        dto.setPatientName(app.getPatient().getFullName());
        dto.setDoctorId(app.getDoctor().getId());
        dto.setDoctorName(app.getDoctor().getFullName());
        dto.setAppointmentTime(app.getAppointmentTime());
        dto.setStatus(app.getStatus());
        dto.setNotes(app.getNotes());
        dto.setCreatedAt(app.getCreatedAt());
        return dto;
    }

    public Page<AppointmentDTO> getPatientHistory(Long patientId, Pageable pageable) {
        return appointmentRepository.findByPatientId(patientId, pageable)
                .map(this::convertToDTO);
    }
    @Transactional
    public Appointment approveAppointment(Long appointmentId, Long doctorId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException("Không có quyền phê duyệt lịch này");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new RuntimeException("Lịch khám không ở trạng thái chờ phê duyệt");
        }

        appointment.setStatus(AppointmentStatus.APPROVED);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment rejectAppointment(Long appointmentId, Long doctorId, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException("Không có quyền từ chối lịch này");
        }

        appointment.setStatus(AppointmentStatus.REJECTED);
        appointment.setNotes(appointment.getNotes() + " | Lý do từ chối: " + reason);
        return appointmentRepository.save(appointment);
    }
}