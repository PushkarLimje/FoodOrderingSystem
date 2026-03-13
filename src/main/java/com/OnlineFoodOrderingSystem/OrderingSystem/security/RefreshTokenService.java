package com.OnlineFoodOrderingSystem.OrderingSystem.security;

import com.OnlineFoodOrderingSystem.OrderingSystem.entity.AppUser;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.RefreshToken;
import com.OnlineFoodOrderingSystem.OrderingSystem.repository.AppUserRepository;
import com.OnlineFoodOrderingSystem.OrderingSystem.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    // How long a refresh token lives — 7 days in milliseconds
    private static final long REFRESH_TOKEN_EXPIRY_MS = 7 * 24 * 60 * 60 * 1000L;

    private final RefreshTokenRepository refreshTokenRepository;
    private final AppUserRepository userRepository;


    // Called on login — creates (or replaces) a refresh token for the user
    @Transactional
    public RefreshToken createRefreshToken(String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Delete any existing refresh token for this user (one token per user)
        refreshTokenRepository.deleteByAppUser(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .appUser(user)
                .token(UUID.randomUUID().toString()) // Random, unguessable token
                .expiryDate(Instant.now().plusMillis(REFRESH_TOKEN_EXPIRY_MS))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    // Called on /auth/refresh — finds and validates the token
    public RefreshToken verifyExpiration(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            // Token expired — delete it and force re-login
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("Refresh token expired. Please log in again.");
        }

        return refreshToken;
    }

    // Called on logout — invalidates the token
    @Transactional
    public void deleteByUsername(String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        refreshTokenRepository.deleteByAppUser(user);
    }


}
