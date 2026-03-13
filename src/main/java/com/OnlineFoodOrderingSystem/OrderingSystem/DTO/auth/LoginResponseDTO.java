package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.auth;


import lombok.*;

@Getter
@AllArgsConstructor
public class LoginResponseDTO {
    private String accessToken;
    private String refreshToken;
    private String username;
    private String role;
}
