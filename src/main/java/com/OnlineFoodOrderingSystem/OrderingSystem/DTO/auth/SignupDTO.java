package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;


@Data       // Includes @Getter, @Setter, @ToString, @EqualsAndHashCode — no need to repeat them
public class SignupDTO {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6,message = "Password must be at least 6 characters")
    private String password;

    // Only CUSTOMER or OWNER allowed on signup — ADMIN is assigned manually in DB
    @NotBlank(message = "Role is required")
    @Pattern(regexp = "CUSTOMER|OWNER", message = "Role must be CUSTOMER or OWNER")
    private String role;
}
