package com.lifebalance.user.service;

import com.lifebalance.auth.dto.LoginRequest;
import com.lifebalance.auth.dto.LoginResponse;
import com.lifebalance.security.JwtUtil;
import com.lifebalance.user.entity.User;
import com.lifebalance.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public User register(User user) {
        log.info("Registering new user: {}", user.getEmail());

    log.debug("User registration request: {}", user);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public Optional<User> getUserByEmail(String email){
        return userRepository.findByEmail(email);
    }

}
