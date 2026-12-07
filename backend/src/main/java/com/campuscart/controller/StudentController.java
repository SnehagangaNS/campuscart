package com.campuscart.controller;

import com.campuscart.dto.StudentDto;
import com.campuscart.dto.UpdateProfileRequest;
import com.campuscart.security.SecurityUtils;
import com.campuscart.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/me")
    public ResponseEntity<StudentDto> getMe() {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(studentService.getCurrentProfile(studentId));
    }

    @PutMapping("/me")
    public ResponseEntity<StudentDto> updateMe(@Valid @RequestBody UpdateProfileRequest request) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(studentService.updateCurrentProfile(studentId, request));
    }
}
