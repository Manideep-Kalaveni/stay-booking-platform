package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.UserProfileRequestDTO;
import com.manideep.staybooking.dto.UserResponseDTO;
import com.manideep.staybooking.entity.User;
import org.jspecify.annotations.Nullable;

public interface UserService {
    User getUserById(Long userId);
    void updateUserInfo(UserProfileRequestDTO userProfileRequestDTO);
    UserResponseDTO getUserInfo();
}
