package com.campuscart.service;

import com.campuscart.dto.StudentDto;
import com.campuscart.dto.UpdateProfileRequest;

public interface StudentService {
    StudentDto getCurrentProfile(Long studentId);
    StudentDto updateCurrentProfile(Long studentId, UpdateProfileRequest request);
}
