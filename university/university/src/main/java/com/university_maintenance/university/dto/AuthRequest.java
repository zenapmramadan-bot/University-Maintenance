package com.university_maintenance.university.dto;
import lombok.Data;
@Data
public class AuthRequest {
    private String name;
    private String email;
    private String password;
    private String role;
}
