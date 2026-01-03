package com.manideep.staybooking.dto;

import com.manideep.staybooking.entity.enums.Gender;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UserProfileRequestDTO {
    private String name;
    private LocalDate dateOfBirth;
    private Gender gender;
}
