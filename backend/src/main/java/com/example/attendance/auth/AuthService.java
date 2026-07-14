package com.example.attendance.auth;

import com.example.attendance.auth.dto.LoginRequest;
import com.example.attendance.auth.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
