package com.carrepair.service;

import com.carrepair.dto.*;

import java.util.List;

public interface UserService {

    List<UserResponse> listUsers();

    UserResponse createUser(UserCreateRequest request);

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void resetPassword(Long id, UserResetPasswordRequest request);
}
