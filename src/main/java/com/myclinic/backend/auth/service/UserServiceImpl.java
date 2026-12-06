package com.myclinic.backend.auth.service;

import com.myclinic.backend.auth.entity.UserAuth;
import com.myclinic.backend.auth.jwt.JwtUtil;
import com.myclinic.backend.auth.model.response.LoginResponse;
import com.myclinic.backend.auth.model.request.RefreshTokenRequest;
import com.myclinic.backend.auth.service.repoHandler.UserAuthRepoHandler;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import static com.myclinic.backend.auth.constants.AuthConstants.INVALID_CREDENTIALS;
import static com.myclinic.backend.auth.constants.AuthConstants.LOGIN_SUCCESSFUL;

@Service
public class UserServiceImpl implements UserService {

    private final UserAuthRepoHandler userAuthRepoHandler;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserAuthRepoHandler userAuthRepoHandler, BCryptPasswordEncoder bCryptPasswordEncoder, JwtUtil jwtUtil) {
        this.userAuthRepoHandler = userAuthRepoHandler;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(String username, String password) {
        UserAuth user = userAuthRepoHandler.findByUserName(username)
                .orElseThrow(() -> new UsernameNotFoundException(INVALID_CREDENTIALS));

        if (!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }

        String token = jwtUtil.generateToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);

        return new LoginResponse(LOGIN_SUCCESSFUL, token, refreshToken, user.getRole(),user.getTenantId());
    }

    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        try {
            String refreshToken = request.getRefreshToken();
            if (refreshToken == null || !jwtUtil.isRefreshToken(refreshToken)) {
                throw new BadCredentialsException("Invalid refresh token");
            }
            UUID userId = UUID.fromString(jwtUtil.extractUserId(refreshToken));
            UserAuth user = userAuthRepoHandler.findByUserId(userId)
                    .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
            return new LoginResponse(LOGIN_SUCCESSFUL, jwtUtil.generateToken(user),
                    jwtUtil.generateRefreshToken(user), user.getRole(), user.getTenantId());
        } catch (BadCredentialsException e) {
            throw e;
        } catch (Exception e) {
            throw new BadCredentialsException("Invalid refresh token", e);
        }
    }
}
