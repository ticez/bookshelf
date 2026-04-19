package ru.bookshelf.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.bookshelf.dto.AuthDto;
import ru.bookshelf.entity.User;
import ru.bookshelf.repository.UserRepository;
import ru.bookshelf.security.JwtUtil;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты AuthService")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Регистрация нового пользователя — успешно")
    void register_shouldCreateUserAndReturnToken() {
        AuthDto.RegisterRequest request = new AuthDto.RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("new@test.com");
        request.setPassword("password123");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtUtil.generateToken("newuser")).thenReturn("jwt_token_123");

        AuthDto.AuthResponse response = authService.register(request);

        assertThat(response.getToken()).isEqualTo("jwt_token_123");
        assertThat(response.getUsername()).isEqualTo("newuser");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Регистрация — имя уже занято, бросает исключение")
    void register_whenUsernameExists_shouldThrowException() {
        AuthDto.RegisterRequest request = new AuthDto.RegisterRequest();
        request.setUsername("existinguser");
        request.setEmail("any@test.com");
        request.setPassword("pass");

        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("уже существует");
    }

    @Test
    @DisplayName("Вход — успешно, возвращает токен")
    void login_shouldReturnToken() {
        AuthDto.LoginRequest request = new AuthDto.LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        when(jwtUtil.generateToken("testuser")).thenReturn("valid_token");

        AuthDto.AuthResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("valid_token");
        assertThat(response.getUsername()).isEqualTo("testuser");
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}
