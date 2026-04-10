package com.devassist.controller;

import com.devassist.dto.AuthResponse;
import com.devassist.dto.LoginRequest;
import com.devassist.dto.SignupRequest;
import com.devassist.model.User;
import com.devassist.repository.UserRepository;
import com.devassist.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // ──────────────────────────────────────────────
    // SIGNUP
    // POST /api/auth/signup
    // Body: { fullName, email, role, password }
    // ──────────────────────────────────────────────
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {

        // ✅ 1. Validate fullName
        if (request.getFullName() == null || request.getFullName().trim().length() < 2) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse("Full name must be at least 2 characters."));
        }

        // ✅ 2. Validate email format
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (request.getEmail() == null || !request.getEmail().matches(emailRegex)) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse("Please enter a valid email address."));
        }

        // ✅ 3. Validate password strength
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse("Password must be at least 6 characters."));
        }

        // ✅ 4. Check if email already registered
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new AuthResponse("Email already registered. Please login."));
        }

        // ✅ 5. Validate role
        String role = request.getRole();
        if (!"DEVELOPER".equalsIgnoreCase(role) && !"FRESHER".equalsIgnoreCase(role)) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse("Role must be DEVELOPER or FRESHER"));
        }

        // ✅ 6. Save user
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(role.toUpperCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        // ✅ 7. Generate token
        String token = jwtUtil.generateToken(user.getEmail());

        return ResponseEntity.ok(
                new AuthResponse(token, user.getRole(), user.getFullName())
        );
    }

    // ──────────────────────────────────────────────
    // LOGIN
    // POST /api/auth/login
    // Body: { email, password }
    // ──────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        User dbUser = userRepository.findByEmail(request.getEmail());

        if (dbUser == null || !passwordEncoder.matches(request.getPassword(), dbUser.getPassword())) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse("Invalid email or password"));
        }

        String token = jwtUtil.generateToken(dbUser.getEmail());
        return ResponseEntity.ok(new AuthResponse(token, dbUser.getRole(), dbUser.getFullName()));
    }
}