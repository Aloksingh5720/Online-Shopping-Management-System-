package com.Ecomerce.demo.Security;

import com.Ecomerce.demo.Dto.AuthResponseDto;
import com.Ecomerce.demo.Dto.LoginRequestDto;
import com.Ecomerce.demo.Dto.RegisterRequestDto;
import com.Ecomerce.demo.Dto.UserResponseDto;

public interface AuthService {

    UserResponseDto registerUser(RegisterRequestDto requestDto);

    AuthResponseDto login(LoginRequestDto requestDto);
}
