package com.controller;

import com.dto.request.UserRequest;
import com.dto.response.UserDTO;
import com.entity.MedicalRecord;
import com.entity.User;
import com.service.MedicalRecordService;
import com.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/admin/users")
public class UserController {

    private final UserService userService;
    private final MedicalRecordService medicalRecordService;

    public UserController(
            UserService userService,
            MedicalRecordService medicalRecordService
    ) {
        this.userService = userService;
        this.medicalRecordService = medicalRecordService;
    }

    @PostMapping
    public ResponseEntity<User> create(
            @RequestBody UserRequest request
    ) {
        return ResponseEntity
                .status(201)
                .body(userService.createUser(request));
    }

    @GetMapping
    public ResponseEntity<Page<UserDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search
    ) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt").descending()
                );

        return ResponseEntity.ok(
                userService.getAllUsers(pageable, search)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                userService.getUserById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(
            @PathVariable Long id,
            @RequestBody UserRequest request
    ) {
        return ResponseEntity.ok(
                userService.updateUser(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload")
    public ResponseEntity<MedicalRecord> upload(
            @RequestParam Long patientId,
            @RequestParam Long doctorId,
            @RequestParam MultipartFile file,
            @RequestParam String description
    ) throws IOException {

        return ResponseEntity.ok(
                medicalRecordService.uploadRecord(
                        patientId,
                        doctorId,
                        file,
                        description
                )
        );
    }
}