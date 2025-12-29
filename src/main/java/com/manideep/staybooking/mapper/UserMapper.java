package com.manideep.staybooking.mapper;

import com.manideep.staybooking.dto.SignUpRequestDTO;
import com.manideep.staybooking.dto.UserResponseDTO;
import com.manideep.staybooking.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponseDTO toDTO(User user);
    User toEntity(SignUpRequestDTO signUpRequestDTO);
}
