package com.auth.auth_api.service;

import com.auth.auth_api.dto.LoginRequest;
import com.auth.auth_api.dto.RegisterRequest;
import com.auth.auth_api.dto.UserResponse;
import com.auth.auth_api.entity.Users;
import com.auth.auth_api.repository.UsersRepo;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UsersRepo usersRepo;

    public UserService(UsersRepo usersRepo) {
        this.usersRepo = usersRepo;
    }

    public UserResponse register(RegisterRequest request) {
        if (usersRepo.existsById(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        Users user = new Users(request.getEmail(), request.getName(), request.getPassword());
        Users savedUser = usersRepo.save(user);

        return new UserResponse(savedUser.getEmail(), savedUser.getName());
    }

    // Support existing addUser method
    public Users addUser(Users user) {
        return usersRepo.save(user);
    }

    public boolean loginUser(LoginRequest loginRequest) {
        Optional<Users> userOpt = usersRepo.findById(loginRequest.getUserId());

        if (userOpt.isEmpty()) {
            return false;
        }

        Users user = userOpt.get();
        return user.getPassword().equals(loginRequest.getPassword());
    }

    public Optional<UserResponse> getUserByEmail(String email) {
        return usersRepo.findById(email)
                .map(u -> new UserResponse(u.getEmail(), u.getName()));
    }
}
