package com.service;

import com.dto.request.ChangePasswordRequest;
import com.dto.request.LoginRequest;
import com.dto.request.RegisterRequest;
import com.dto.response.LoginResponse;
import com.entity.Role;
import com.entity.TokenBlacklist;
import com.entity.User;
import com.repository.TokenBlacklistRepository;
import com.repository.UserRepository;
import com.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TokenBlacklistRepository blacklistRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            TokenBlacklistRepository blacklistRepository,
            JwtTokenProvider jwtTokenProvider,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.blacklistRepository = blacklistRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {

        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.getUsername(),
                                    request.getPassword()
                            )
                    );

            User user = (User) authentication.getPrincipal();

            if (user == null || user.getId() == null) {
                throw new RuntimeException("User không hợp lệ");
            }

            String accessToken =
                    jwtTokenProvider.generateAccessToken(
                            user.getId(),
                            user.getRole().name()
                    );

            String refreshToken =
                    jwtTokenProvider.generateRefreshToken(
                            user.getId()
                    );

            return new LoginResponse(
                    accessToken,
                    refreshToken,
                    "Bearer",
                    user.getRole().name()
            );

        } catch (Exception e) {
            throw new BadCredentialsException(
                    "Sai tài khoản hoặc mật khẩu"
            );
        }
    }

    public LoginResponse refreshToken(String refreshToken) {

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new RuntimeException(
                    "Refresh token không hợp lệ"
            );
        }

        String userId =
                jwtTokenProvider.getUserIdFromToken(refreshToken);

        User user =
                userRepository.findById(Long.parseLong(userId))
                        .orElseThrow(() ->
                                new RuntimeException("User not found"));

        String newAccessToken =
                jwtTokenProvider.generateAccessToken(
                        user.getId(),
                        user.getRole().name()
                );

        return new LoginResponse(
                newAccessToken,
                refreshToken,
                "Bearer",
                user.getRole().name()
        );
    }

    public void logout(String token) {

        TokenBlacklist blacklist = new TokenBlacklist();

        blacklist.setToken(token);

        blacklist.setExpiryDate(
                LocalDateTime.now().plusDays(1)
        );

        blacklistRepository.save(blacklist);
    }

    public User registerPatient(RegisterRequest request) {

        if (userRepository.existsByUsername(
                request.getUsername())) {

            throw new RuntimeException(
                    "Username đã tồn tại"
            );
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .fullName(request.getFullName())
                .role(Role.PATIENT)
                .active(true)
                .build();

        return userRepository.save(user);
    }

    public void changePassword(
            Long userId,
            ChangePasswordRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!passwordEncoder.matches(
                request.getOldPassword(),
                user.getPassword()
        )) {

            throw new RuntimeException(
                    "Mật khẩu cũ không đúng"
            );
        }

        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()
                )
        );

        userRepository.save(user);
    }

    public void forgotPassword(String username) {

        User user =
                userRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new RuntimeException("User not found"));

        String resetToken =
                jwtTokenProvider.generateResetToken(
                        user.getId()
                );

        System.out.println(
                "Reset token for "
                        + username
                        + ": "
                        + resetToken
        );
    }
}