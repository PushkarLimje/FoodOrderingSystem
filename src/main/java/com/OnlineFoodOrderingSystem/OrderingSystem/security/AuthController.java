package com.OnlineFoodOrderingSystem.OrderingSystem.security;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.auth.LoginDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.auth.LoginResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.auth.RefreshRequestDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.auth.SignupDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.RefreshToken;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

import com.OnlineFoodOrderingSystem.OrderingSystem.security.RefreshTokenService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/signup")
    public ResponseEntity<?> register(@Valid @RequestBody SignupDTO dto) {

        String response = authService.signup(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

        //new ApiResponse("User registered successfully")  check return function
//      return ResponseEntity.ok(authService.signup(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginDTO dto) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                dto.getUsername(),
                                dto.getPassword()
                        )
                );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        String accessToken = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());

        String role = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER");

        return ResponseEntity
                .ok(new LoginResponseDTO(
                        accessToken,
                        refreshToken.getToken(),
                        userDetails.getUsername(),
                        role
                ));
    }

    // Client sends expired JWT + refresh token → gets a new JWT back
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refreshToken(@RequestBody RefreshRequestDTO request) {
        RefreshToken validated = refreshTokenService.verifyExpiration(request.getRefreshToken());

        UserDetails userDetails = validated.getAppUser();
        String newAccessToken = jwtService.generateToken(userDetails);

        return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
    }

    // Invalidates the refresh token — client should also discard the JWT
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@AuthenticationPrincipal UserDetails userDetails) {
        refreshTokenService.deleteByUsername(userDetails.getUsername());
        return ResponseEntity.ok("Logged out successfully");
    }
}
