package com.manideep.staybooking.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponseDTO {
    private String jwtToken;
    private String refreshToken;
}
