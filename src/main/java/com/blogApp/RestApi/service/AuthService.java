package com.blogApp.RestApi.service;

import com.blogApp.RestApi.dto.LoginDto;
import com.blogApp.RestApi.dto.RegisterDto;

public interface AuthService {
    String login(LoginDto loginDto);

    String register(RegisterDto registerDto);
}
