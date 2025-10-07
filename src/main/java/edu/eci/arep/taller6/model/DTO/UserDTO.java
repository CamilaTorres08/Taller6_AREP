package edu.eci.arep.taller6.model.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserDTO {
    @NotBlank(message="Username is required")
    String username;
    @NotBlank(message="Password is required")
    String password;

    public @NotBlank(message = "Username is required") String getUsername() {
        return username;
    }

    public @NotBlank(message = "Password is required") String getPassword() {
        return password;
    }
}
