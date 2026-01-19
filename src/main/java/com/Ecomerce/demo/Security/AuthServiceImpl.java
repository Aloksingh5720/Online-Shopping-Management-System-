package com.Ecomerce.demo.Security;

import com.Ecomerce.demo.Dto.AuthResponseDto;
import com.Ecomerce.demo.Dto.LoginRequestDto;
import com.Ecomerce.demo.Dto.RegisterRequestDto;
import com.Ecomerce.demo.Dto.UserResponseDto;
import com.Ecomerce.demo.Entity.Role;
import com.Ecomerce.demo.Entity.User;
import com.Ecomerce.demo.Repository.UserRepository;
import com.Ecomerce.demo.Security.AuthService;
import com.Ecomerce.demo.Security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public UserResponseDto registerUser(RegisterRequestDto requestDto) {
        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = User.builder()
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .role(Role.ROLE_USER)
                .build();

        User saved = userRepository.save(user);

        UserResponseDto dto = new UserResponseDto();
        dto.setId(saved.getId());
        dto.setName(saved.getName());
        dto.setEmail(saved.getEmail());
        dto.setRole(saved.getRole().name());

        return dto;
    }

    @Override
    public AuthResponseDto login(LoginRequestDto requestDto) {

        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return new AuthResponseDto(token, user.getRole().name());
    }
}
