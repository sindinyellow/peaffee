package com.peaffee.service;

import com.peaffee.dto.AuthResponse;
import com.peaffee.dto.UserResponse;
import com.peaffee.dto.auth.ForgotPasswordRequest;
import com.peaffee.dto.auth.LoginRequest;
import com.peaffee.dto.auth.RegisterRequest;
import com.peaffee.dto.auth.ResetPasswordRequest;
import com.peaffee.entity.User;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.UserRepository;
import com.peaffee.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final GoogleIdentityService googleIdentityService;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil, EmailService emailService,
                       GoogleIdentityService googleIdentityService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
        this.googleIdentityService = googleIdentityService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            throw ApiException.conflict("An account with this email already exists");
        }
        String username = (req.username() == null || req.username().isBlank())
                ? deriveUsername(email) : req.username().trim();
        if (userRepository.findByUsername(username).isPresent()) {
            throw ApiException.conflict("This username is already taken");
        }
        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName().trim());
        userRepository.save(user);
        return toAuthResponse(user);
    }

    /** Login with username OR email. */
    public AuthResponse login(LoginRequest req) {
        String identifier = req.identifier().trim();
        User user = userRepository.findByEmailOrUsername(identifier)
                .orElseThrow(() -> ApiException.unauthorized("Invalid username or password"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Invalid username or password");
        }
        return toAuthResponse(user);
    }

    private String deriveUsername(String email) {
        String base = email.split("@")[0].replaceAll("[^a-zA-Z0-9_.-]", "");
        if (base.isEmpty()) base = "user";
        String candidate = base;
        int suffix = 1;
        while (userRepository.findByUsername(candidate).isPresent()) {
            candidate = base + suffix++;
        }
        return candidate;
    }

    /** Always returns ok (no account leak) — reset email sent only if the account exists. */
    public void forgotPassword(ForgotPasswordRequest req) {
        String email = req.email().trim().toLowerCase();
        userRepository.findByEmail(email).ifPresent(user -> {
            byte[] bytes = new byte[32];
            secureRandom.nextBytes(bytes);
            String token = HexFormat.of().formatHex(bytes);
            user.setResetToken(token);
            user.setResetTokenExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));
            userRepository.save(user);
            emailService.sendResetPasswordEmail(email, token);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        User user = userRepository.findByResetTokenAndResetTokenExpiresAtAfter(req.token(), Instant.now())
                .orElseThrow(() -> ApiException.badRequest("Reset token is invalid or has expired"));
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setResetToken(null);
        user.setResetTokenExpiresAt(null);
        userRepository.save(user);
    }

    public UserResponse me(Long uid) {
        User user = userRepository.findById(uid)
                .orElseThrow(() -> ApiException.unauthorized("Not authenticated"));
        return UserResponse.from(user);
    }

    @Transactional
    public AuthResponse googleLogin(com.peaffee.dto.auth.GoogleAuthRequest req) {
        GoogleIdentityService.GoogleUser google = googleIdentityService.verify(req.credential());

        User user = userRepository.findByEmail(google.email()).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(google.email());
            newUser.setUsername(deriveUsername(google.email()));
            newUser.setPasswordHash(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));
            newUser.setFullName(google.name());
            return userRepository.save(newUser);
        });

        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(jwtUtil.generateToken(user), UserResponse.from(user));
    }
}
