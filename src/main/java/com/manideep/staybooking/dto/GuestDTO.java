package com.manideep.staybooking.dto;

import com.manideep.staybooking.entity.User;
import com.manideep.staybooking.entity.enums.Gender;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GuestDTO {
    private Long id;
    private User user;
    private String name;
    private Gender gender;
    private Integer age;
}
