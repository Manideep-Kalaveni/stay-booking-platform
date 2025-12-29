package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.LoginRequestDTO;
import com.manideep.staybooking.dto.LoginResponseDTO;
import com.manideep.staybooking.dto.SignUpRequestDTO;
import com.manideep.staybooking.dto.UserResponseDTO;

public interface AuthService {
    UserResponseDTO signUp(SignUpRequestDTO signUpRequestDTO);
    LoginResponseDTO login(LoginRequestDTO loginRequestDTO);
    String refresh(String refresh);
}
