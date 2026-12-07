package com.campuscart.validation;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * Centralized regular expressions (TOC concept) for validating
 * emails, Indian/campus phone numbers, student IDs, and safe image types.
 */
public final class ValidationPatterns {

    private ValidationPatterns() {}

    public static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(?:\\+91[-\\s]?)?[6-9]\\d{9}$"
    );

    public static final Pattern PASSWORD_STRENGTH_PATTERN = Pattern.compile(
            "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$"
    );

    public static final Set<String> ALLOWED_IMAGE_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
    );

    public static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".webp"
    );
}
