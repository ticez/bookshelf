package ru.bookshelf.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthDto {
    @Data
    @Schema(description = "Запрос на регистрацию")
    public static class RegisterRequest {
        @NotBlank(message = "Имя пользователя не может быть пустым")
        @Size(min = 3, max = 50)
        @Schema(description = "Имя пользователя", example = "ivan_petrov")
        private String username;

        @NotBlank(message = "Пароль не может быть пустым")
        @Size(min = 6, message = "Пароль должен содержать не менее 6 символов")
        @Schema(description = "Пароль", example = "password123")
        private String password;

        @NotBlank
        @Email(message = "Некорректный email")
        @Schema(description = "Email", example = "ivan@example.com")
        private String email;
    }

    @Data
    @Schema(description = "Запрос на вход")
    public static class LoginRequest {
        @NotBlank
        @Schema(description = "Имя пользователя", example = "ivan_petrov")
        private String username;

        @NotBlank
        @Schema(description = "Пароль", example = "password123")
        private String password;
    }

    @Data
    @Schema(description = "Ответ с JWT токеном")
    public static class AuthResponse {
        @Schema(description = "JWT токен")
        private String token;
        @Schema(description = "Имя пользователя")
        private String username;

        public AuthResponse(String token, String username) {
            this.token = token;
            this.username = username;
        }
    }
}
