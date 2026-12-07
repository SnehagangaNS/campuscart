package com.campuscart.service.impl;

import com.campuscart.dto.StudentDto;
import com.campuscart.dto.UpdateProfileRequest;
import com.campuscart.entity.Student;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.StudentRepository;
import com.campuscart.service.StudentService;
import com.campuscart.validation.ValidationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final ValidationService validationService;
    private final EntityMapper entityMapper;

    public StudentServiceImpl(
            StudentRepository studentRepository,
            ValidationService validationService,
            EntityMapper entityMapper) {
        this.studentRepository = studentRepository;
        this.validationService = validationService;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDto getCurrentProfile(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
        return entityMapper.toStudentDto(student);
    }

    @Override
    @Transactional
    public StudentDto updateCurrentProfile(Long studentId, UpdateProfileRequest request) {
        validationService.validatePhone(request.getPhoneNumber());

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));

        student.setFullName(request.getFullName().trim());
        student.setDepartment(request.getDepartment().trim());
        student.setSemester(request.getSemester());
        student.setPhoneNumber(request.getPhoneNumber().trim());
        student.setBio(request.getBio() != null ? request.getBio().trim() : null);

        Student updated = studentRepository.save(student);
        return entityMapper.toStudentDto(updated);
    }
}
