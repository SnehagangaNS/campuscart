package com.campuscart.dto;

public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private StudentDto student;

    public AuthResponse() {}

    public AuthResponse(String token, StudentDto student) {
        this.token = token;
        this.student = student;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public StudentDto getStudent() { return student; }
    public void setStudent(StudentDto student) { this.student = student; }
}
