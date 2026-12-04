package com.expenseflow.api.service;

import com.expenseflow.api.dto.AuthResponse;
import com.expenseflow.api.dto.LoginRequest;
import com.expenseflow.api.dto.RegisterRequest;
import com.expenseflow.api.dto.UserResponse;
import com.expenseflow.api.entity.Users;
import com.expenseflow.api.exception.EmailAlreadyRegisteredException;
import com.expenseflow.api.repository.UsersRepo;
import com.expenseflow.api.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final UsersRepo usersRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UsersRepo usersRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usersRepo = usersRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Creates a new account; an existing email is refused, never overwritten. */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (usersRepo.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException(email);
        }
        Users saved = usersRepo.save(new Users(email, request.name().trim(), passwordEncoder.encode(request.password())));
        return new UserResponse(saved.getEmail(), saved.getName());
    }

    /** Checks the password against its BCrypt hash and issues a token. Same error for unknown email and wrong password. */
    public AuthResponse login(LoginRequest request) {
        Users user = usersRepo.findByEmail(normalize(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("bad credentials"));
        return new AuthResponse(jwtService.issue(user.getEmail(), user.getName()), jwtService.lifetimeSeconds(),
                user.getEmail(), user.getName());
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
