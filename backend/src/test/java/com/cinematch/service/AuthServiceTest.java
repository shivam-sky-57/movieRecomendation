package com.cinematch.service;

import com.cinematch.config.JwtProperties;
import com.cinematch.dto.auth.AuthResponse;
import com.cinematch.dto.auth.LoginRequest;
import com.cinematch.dto.auth.RegisterRequest;
import com.cinematch.entity.User;
import com.cinematch.entity.UserRole;
import com.cinematch.exception.EmailAlreadyExistsException;
import com.cinematch.repository.UserRepository;
import com.cinematch.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    JwtTokenProvider jwtTokenProvider;

    AuthService authService;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret("test-secret-that-is-at-least-256-bits-long-for-hs256-algorithm-padding");
        props.setExpiryMs(3_600_000L);
        props.setRefreshExpiryMs(86_400_000L);
        jwtTokenProvider = new JwtTokenProvider(props);
        authService = new AuthService(userRepository, passwordEncoder, jwtTokenProvider);
    }

    @Test
    void registerSuccessfully() {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u = User.builder()
                    .id(UUID.randomUUID())
                    .email(u.getEmail())
                    .passwordHash(u.getPasswordHash())
                    .name(u.getName())
                    .role(UserRole.USER)
                    .build();
            return u;
        });

        AuthResponse response = authService.register(
                new RegisterRequest("new@example.com", "Password1", "New User"));

        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.refreshToken()).isNotBlank();
        assertThat(response.tokenType()).isEqualTo("Bearer");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerDuplicateEmailThrows() {
        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);

        assertThatThrownBy(() ->
                authService.register(new RegisterRequest("dup@example.com", "Password1", "User")))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    void passwordIsHashed() {
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return User.builder().id(UUID.randomUUID()).email(u.getEmail())
                    .passwordHash(u.getPasswordHash()).name(u.getName()).role(UserRole.USER).build();
        });

        authService.register(new RegisterRequest("hash@example.com", "Password1", "User"));

        verify(userRepository).save(argThat(u ->
                u.getPasswordHash() != null &&
                !u.getPasswordHash().equals("Password1") &&
                u.getPasswordHash().startsWith("$2a$")));
    }

    @Test
    void loginSuccessfully() {
        String rawPassword = "Password1";
        String hashed = passwordEncoder.encode(rawPassword);
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("login@example.com")
                .passwordHash(hashed)
                .name("Login User")
                .role(UserRole.USER)
                .build();

        when(userRepository.findByEmail("login@example.com")).thenReturn(Optional.of(user));

        AuthResponse response = authService.login(new LoginRequest("login@example.com", rawPassword));

        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.refreshToken()).isNotBlank();
    }

    @Test
    void loginWrongPasswordThrows() {
        String hashed = passwordEncoder.encode("CorrectPassword1");
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("bad@example.com")
                .passwordHash(hashed)
                .name("Bad User")
                .role(UserRole.USER)
                .build();

        when(userRepository.findByEmail("bad@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() ->
                authService.login(new LoginRequest("bad@example.com", "WrongPassword1")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
