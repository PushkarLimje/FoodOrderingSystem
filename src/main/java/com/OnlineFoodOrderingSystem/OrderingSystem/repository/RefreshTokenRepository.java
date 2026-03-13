package com.OnlineFoodOrderingSystem.OrderingSystem.repository;

import com.OnlineFoodOrderingSystem.OrderingSystem.entity.AppUser;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository  extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);

    // Used on logout to delete the token for a user
    void deleteByAppUser(AppUser appUser);
}
