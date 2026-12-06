package com.myclinic.backend.auth.service;

import com.myclinic.backend.auth.model.response.LoginResponse;
import com.myclinic.backend.auth.model.request.RefreshTokenRequest;

public interface UserService {

    LoginResponse login(String username, String password);
    LoginResponse refreshToken(RefreshTokenRequest request);
}
