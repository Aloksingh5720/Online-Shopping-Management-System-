package com.Ecomerce.demo.Controller;


import com.Ecomerce.demo.Entity.Role;
import com.Ecomerce.demo.Entity.User;
import com.Ecomerce.demo.Repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin-setup")
public class AdminSetupController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSetupController(UserRepository userRepository,
                                PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ⚠️ CALL ONLY ONCE
    @PostMapping("/create")
    public ResponseEntity<String> createAdmin() {

        String adminEmail = "admin@ecom.com";
        String adminPassword = "admin123";

        // Check if admin already exists
        if (userRepository.existsByEmail(adminEmail)) {
            return ResponseEntity.ok("Admin already created");
        }

        User admin = User.builder()
                .name("System Admin")
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ROLE_ADMIN)
                .build();

        userRepository.save(admin);

        return ResponseEntity.ok("Admin created successfully");
    }
}
