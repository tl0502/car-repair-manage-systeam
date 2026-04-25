package com.carrepair.service;

import com.carrepair.dto.LoginRequest;
import com.carrepair.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
