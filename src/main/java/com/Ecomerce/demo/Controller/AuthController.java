package com.Ecomerce.demo.Controller;

import com.Ecomerce.demo.Dto.AuthResponseDto;
import com.Ecomerce.demo.Dto.LoginRequestDto;
import com.Ecomerce.demo.Dto.RegisterRequestDto;
import com.Ecomerce.demo.Dto.UserResponseDto;
import com.Ecomerce.demo.Security.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@RequestBody RegisterRequestDto dto) {
        return ResponseEntity.ok(authService.registerUser(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(authService.login(dto));
    }
}