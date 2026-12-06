package com.myclinic.backend.auth.model.request;

import lombok.Data;

@Data
public class RefreshTokenRequest {
    private String refreshToken;
}
