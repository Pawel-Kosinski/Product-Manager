package pl.edu.pk.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Nazwa użytkownika jest wymagana")
    @Size(min = 3, max = 30, message = "Nazwa użytkownika musi mieć od 3 do 30 znaków")
    @Pattern(regexp = "^[A-Za-z0-9_.-]+$",
            message = "Nazwa użytkownika może zawierać tylko litery, cyfry, _ . -")
    private String username;

    @NotBlank(message = "Hasło jest wymagane")
    @Size(min = 8, max = 100, message = "Hasło musi mieć co najmniej 8 znaków")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
