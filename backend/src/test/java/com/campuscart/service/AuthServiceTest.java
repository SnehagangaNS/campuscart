package com.campuscart.service;

import com.campuscart.config.AppProperties;
import com.campuscart.dto.AuthResponse;
import com.campuscart.dto.RegisterRequest;
import com.campuscart.entity.Role;
import com.campuscart.entity.Student;
import com.campuscart.exception.BadRequestException;
import com.campuscart.exception.ConflictException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.StudentRepository;
import com.campuscart.security.JwtTokenProvider;
import com.campuscart.service.impl.AuthServiceImpl;
import com.campuscart.validation.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private ValidationService validationService;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        AppProperties props = new AppProperties();
        props.getJwt().setSecret("dGVzdC1zZWNyZXQta2V5LWZvci1jYW1wdXMtY2FydC1qd3QtdG9rZW4tc2lnbmluZy0yMDI2");
        props.getJwt().setExpirationMs(3600000L);

        passwordEncoder = new BCryptPasswordEncoder();
        jwtTokenProvider = new JwtTokenProvider(props);
        validationService = new ValidationService(props);
        authService = new AuthServiceImpl(
                studentRepository,
                passwordEncoder,
                authenticationManager,
                jwtTokenProvider,
                validationService,
                new EntityMapper()
        );
    }

    private RegisterRequest validRequest() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Ananya Rao");
        req.setEmail("ananya@campus.edu");
        req.setStudentId("1CC24CS010");
        req.setDepartment("Computer Science");
        req.setSemester(4);
        req.setPhoneNumber("9876543210");
        req.setPassword("Campus@123");
        req.setConfirmPassword("Campus@123");
        return req;
    }

    @Test
    void registerSuccessAssignsStudentRoleAndHashesPassword() {
        RegisterRequest req = validRequest();
        when(studentRepository.existsByEmailIgnoreCase("ananya@campus.edu")).thenReturn(false);
        when(studentRepository.existsByStudentIdIgnoreCase("1CC24CS010")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        AuthResponse response = authService.register(req);

        assertNotNull(response.getToken());
        assertEquals(Role.STUDENT, response.getStudent().getRole());
        assertEquals("ananya@campus.edu", response.getStudent().getEmail());
        verify(studentRepository).save(argThat(saved ->
                passwordEncoder.matches("Campus@123", saved.getPasswordHash())
                        && !saved.getPasswordHash().equals("Campus@123")));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest req = validRequest();
        when(studentRepository.existsByEmailIgnoreCase("ananya@campus.edu")).thenReturn(true);

        assertThrows(ConflictException.class, () -> authService.register(req));
        verify(studentRepository, never()).save(any());
    }

    @Test
    void registerRejectsDuplicateStudentId() {
        RegisterRequest req = validRequest();
        when(studentRepository.existsByEmailIgnoreCase("ananya@campus.edu")).thenReturn(false);
        when(studentRepository.existsByStudentIdIgnoreCase("1CC24CS010")).thenReturn(true);

        assertThrows(ConflictException.class, () -> authService.register(req));
        verify(studentRepository, never()).save(any());
    }

    @Test
    void registerRejectsPasswordMismatch() {
        RegisterRequest req = validRequest();
        req.setConfirmPassword("Different@123");

        assertThrows(BadRequestException.class, () -> authService.register(req));
    }
}
