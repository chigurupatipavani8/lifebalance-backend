package com.lifebalance.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RefreshLoginResponse {

        private String accessToken;
        private String refreshToken;
}