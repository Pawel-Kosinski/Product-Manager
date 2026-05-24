package pl.edu.pk.demo.controller;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import pl.edu.pk.demo.dto.LoginRequest;
import pl.edu.pk.demo.dto.RegisterRequest;
import pl.edu.pk.demo.exception.UsernameAlreadyTakenException;
import pl.edu.pk.demo.model.User;
import pl.edu.pk.demo.repository.UserRepository;
import pl.edu.pk.demo.security.JwtUtil;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository rep, PasswordEncoder enc, JwtUtil jwt) {
        this.userRepository = rep; this.passwordEncoder = enc; this.jwtUtil = jwt;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest body) {
        if (userRepository.findByUsername(body.getUsername()).isPresent()) {
            throw new UsernameAlreadyTakenException(body.getUsername());
        }
        User user = new User();
        user.setUsername(body.getUsername());
        user.setPassword(passwordEncoder.encode(body.getPassword())); // hashowanie
        user.setRole("ROLE_USER");
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Zarejestrowano poprawnie"));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body) {
        User user = userRepository.findByUsername(body.getUsername()).orElse(null);
        if (user != null && passwordEncoder.matches(body.getPassword(), user.getPassword())) {
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
            return ResponseEntity.ok(Map.of("token", token));
        }
        return ResponseEntity.status(401).body(Map.of("error", "Błędne dane logowania"));
    }

    @GetMapping("/admin/test")
    public ResponseEntity<String> adminOnly() {
        return ResponseEntity.ok("Sukces! Masz uprawnienia ADMINA.");
    }
}
