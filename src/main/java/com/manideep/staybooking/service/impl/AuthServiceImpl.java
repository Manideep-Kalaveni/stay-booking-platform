package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.dto.LoginRequestDTO;
import com.manideep.staybooking.dto.LoginResponseDTO;
import com.manideep.staybooking.dto.SignUpRequestDTO;
import com.manideep.staybooking.dto.UserResponseDTO;
import com.manideep.staybooking.entity.User;
import com.manideep.staybooking.entity.enums.Role;
import com.manideep.staybooking.exception.ResourceNotFoundException;
import com.manideep.staybooking.mapper.UserMapper;
import com.manideep.staybooking.repository.UserRepository;
import com.manideep.staybooking.security.JWTService;
import com.manideep.staybooking.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;


    @Override
    public UserResponseDTO signUp(SignUpRequestDTO signUpRequestDTO) {
        String email = signUpRequestDTO.getEmail();

        if(userRepository.existsByEmail(email)){
            throw new ResourceNotFoundException("User already present with email :"+ email);
        }

        User user = userMapper.toEntity(signUpRequestDTO);
        user.setRoles(Set.of(Role.GUEST));
        user.setPassword(passwordEncoder.encode(signUpRequestDTO.getPassword()));

        user = userRepository.save(user);

        return userMapper.toDTO(user);
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
        Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequestDTO.getEmail(),loginRequestDTO.getPassword()));

        User user = (User) authenticate.getPrincipal();

        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
        loginResponseDTO.setJwtToken(jwtService.generateAccessToken(user));
        loginResponseDTO.setRefreshToken(jwtService.generateRefreshToken(user));
        return loginResponseDTO;
    }

    @Override
    public String refresh(String refreshToken) {
        Long id = jwtService.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with Id : "+id));


        return jwtService.generateAccessToken(user);
    }


}
