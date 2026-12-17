package com.eventhub.service;

import com.eventhub.dto.Dtos.*;
import com.eventhub.entity.User;
import com.eventhub.repository.UserRepository;
import com.eventhub.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtUtil jwt) {
        this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest r) {
        if (users.existsByEmail(r.email())) throw new IllegalArgumentException("Email is already registered");
        User u = new User();
        u.setName(r.name()); u.setEmail(r.email()); u.setPassword(encoder.encode(r.password())); u.setRole("USER");
        users.save(u);
        return new AuthResponse(jwt.generate(u.getEmail(), u.getRole()), u.getName(), u.getRole());
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email()).orElseThrow(() -> new BadCredentialsException("bad"));
        if (!encoder.matches(r.password(), u.getPassword())) throw new BadCredentialsException("bad");
        return new AuthResponse(jwt.generate(u.getEmail(), u.getRole()), u.getName(), u.getRole());
    }
}
