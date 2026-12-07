package com.campuscart.validation;

import com.campuscart.config.AppProperties;
import com.campuscart.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

@Service
public class ValidationService {

    private final AppProperties appProperties;

    public ValidationService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public void validateRegistrationInputs(String email, String studentId, String phoneNumber, String password, String confirmPassword) {
        if (!StringUtils.hasText(email) || !ValidationPatterns.EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new BadRequestException("Please enter a valid email address.");
        }

        String allowedDomain = appProperties.getCampus().getAllowedEmailDomain();
        if (StringUtils.hasText(allowedDomain)) {
            String normalizedDomain = allowedDomain.trim().toLowerCase();
            if (!normalizedDomain.startsWith("@")) {
                normalizedDomain = "@" + normalizedDomain;
            }
            if (!email.trim().toLowerCase().endsWith(normalizedDomain)) {
                throw new BadRequestException("Please use your official college email ending with " + normalizedDomain);
            }
        }

        String studentIdRegex = appProperties.getCampus().getStudentIdRegex();
        Pattern studentIdPattern = Pattern.compile(studentIdRegex);
        if (!StringUtils.hasText(studentId) || !studentIdPattern.matcher(studentId.trim().toUpperCase()).matches()) {
            throw new BadRequestException("Student ID / USN must be 6 to 15 uppercase alphanumeric characters.");
        }

        if (!StringUtils.hasText(phoneNumber) || !ValidationPatterns.PHONE_PATTERN.matcher(phoneNumber.trim()).matches()) {
            throw new BadRequestException("Phone number must be a valid 10-digit mobile number.");
        }

        if (!StringUtils.hasText(password) || !ValidationPatterns.PASSWORD_STRENGTH_PATTERN.matcher(password).matches()) {
            throw new BadRequestException("Password must be at least 8 characters and include both letters and numbers.");
        }

        if (!password.equals(confirmPassword)) {
            throw new BadRequestException("Password and confirm password do not match.");
        }
    }

    public void validatePhone(String phoneNumber) {
        if (!StringUtils.hasText(phoneNumber) || !ValidationPatterns.PHONE_PATTERN.matcher(phoneNumber.trim()).matches()) {
            throw new BadRequestException("Phone number must be a valid 10-digit mobile number.");
        }
    }
}
