package com.gulafsha.url_shortener.domain.services;

import com.gulafsha.url_shortener.domain.entities.User;
import com.gulafsha.url_shortener.domain.models.CreateUserCmd;
import com.gulafsha.url_shortener.domain.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void createUser(CreateUserCmd cmd) {
        if (userRepository.existsByEmail(cmd.email())){
            throw new RuntimeException("Email "+cmd.email()+" already exists.");
        }
        var user = new User();
        user.setEmail(cmd.email());
        user.setPassword(passwordEncoder.encode(cmd.password()));
        user.setName(cmd.name());
        user.setRole(cmd.role());
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
    }
}
