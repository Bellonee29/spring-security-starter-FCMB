package com.sample.app.service.serviceImpl;

import com.sample.app.dto.request.ChangePasswordRequest;
import com.sample.app.dto.request.CreateUserRequest;
import com.sample.app.dto.request.UpdateUserRequest;
import com.sample.app.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IUserService {
    @Transactional(readOnly = true)
    List<UserResponse> getAllUsers();

    @Transactional(readOnly = true)
    Page<UserResponse> getAllUsersPaginated(Pageable pageable);

    @Transactional(readOnly = true)
    UserResponse getUserById(String id);

    @Transactional(readOnly = true)
    UserResponse getUserByUsername(String username);

    @Transactional
    UserResponse createUser(CreateUserRequest request);

    @Transactional
    UserResponse updateUser(String id, UpdateUserRequest request);

    @Transactional
    void deleteUser(String id);

    @Transactional
    UserResponse enableUser(String id);

    @Transactional
    UserResponse disableUser(String id);

    @Transactional
    UserResponse lockUser(String id);

    @Transactional
    UserResponse unlockUser(String id);

    @Transactional
    void changePassword(String username, ChangePasswordRequest request);
}
