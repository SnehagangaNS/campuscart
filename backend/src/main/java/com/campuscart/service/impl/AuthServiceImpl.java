package com.campuscart.service.impl;

import com.campuscart.dto.AuthResponse;
import com.campuscart.dto.LoginRequest;
import com.campuscart.dto.RegisterRequest;
import com.campuscart.entity.Role;
import com.campuscart.entity.Student;
import com.campuscart.exception.ConflictException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.StudentRepository;
import com.campuscart.security.JwtTokenProvider;
import com.campuscart.security.StudentUserDetails;
import com.campuscart.service.AuthService;
import com.campuscart.validation.ValidationService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final ValidationService validationService;
    private final EntityMapper entityMapper;

    public AuthServiceImpl(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider,
            ValidationService validationService,
            EntityMapper entityMapper) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.validationService = validationService;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validationService.validateRegistrationInputs(
                request.getEmail(),
                request.getStudentId(),
                request.getPhoneNumber(),
                request.getPassword(),
                request.getConfirmPassword()
        );

        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String normalizedStudentId = request.getStudentId().trim().toUpperCase(Locale.ROOT);

        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this college email already exists.");
        }
        if (studentRepository.existsByStudentIdIgnoreCase(normalizedStudentId)) {
            throw new ConflictException("This Student ID / USN is already registered.");
        }

        Student student = new Student();
        student.setFullName(request.getFullName().trim());
        student.setEmail(normalizedEmail);
        student.setStudentId(normalizedStudentId);
        student.setDepartment(request.getDepartment().trim());
        student.setSemester(request.getSemester());
        student.setPhoneNumber(request.getPhoneNumber().trim());
        student.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        // Always assign STUDENT role on self-registration
        student.setRole(Role.STUDENT);
        student.setEnabled(true);

        Student saved = studentRepository.save(student);
        StudentUserDetails userDetails = new StudentUserDetails(saved);
        String token = jwtTokenProvider.generateToken(userDetails);

        return new AuthResponse(token, entityMapper.toStudentDto(saved));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        StudentUserDetails userDetails = (StudentUserDetails) authentication.getPrincipal();
        Student student = studentRepository.findById(userDetails.getId())
                .orElseThrow();
        String token = jwtTokenProvider.generateToken(userDetails);

        return new AuthResponse(token, entityMapper.toStudentDto(student));
    }
}
