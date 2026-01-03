package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.dto.UserProfileRequestDTO;
import com.manideep.staybooking.dto.UserResponseDTO;
import com.manideep.staybooking.entity.User;
import com.manideep.staybooking.exception.ResourceNotFoundException;
import com.manideep.staybooking.mapper.UserMapper;
import com.manideep.staybooking.repository.UserRepository;
import com.manideep.staybooking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import static com.manideep.staybooking.util.AppUtils.getUser;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService , UserDetailsService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found with Id : "+ userId));
    }

    @Override
    public void updateUserInfo(UserProfileRequestDTO userProfileRequestDTO) {
        User user = getUser();

        if(userProfileRequestDTO.getName() != null) user.setName(userProfileRequestDTO.getName());
        if(userProfileRequestDTO.getGender() != null) user.setGender(userProfileRequestDTO.getGender());
        if(userProfileRequestDTO.getDateOfBirth() != null) user.setDateOfBirth(userProfileRequestDTO.getDateOfBirth());

        userRepository.save(user);
    }

    @Override
    public UserResponseDTO getUserInfo() {
        User user = getUser();
        return userMapper.toDTO(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username).orElse(null);
    }
}
