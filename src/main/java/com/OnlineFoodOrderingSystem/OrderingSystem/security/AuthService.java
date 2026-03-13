package com.OnlineFoodOrderingSystem.OrderingSystem.security;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.auth.SignupDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.AppUser;
import com.OnlineFoodOrderingSystem.OrderingSystem.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String signup(SignupDTO request) {

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        AppUser user = new AppUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Role comes from request — validated to only allow CUSTOMER or OWNER
        // ADMIN must be assigned manually in the database
        user.setRole(request.getRole());

        userRepository.save(user);

        return "User registered successfully"+ request.getRole();
    }
}
