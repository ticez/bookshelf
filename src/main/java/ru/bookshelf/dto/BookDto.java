package ru.bookshelf.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import ru.bookshelf.entity.ReadingStatus;

import java.time.LocalDateTime;

public class BookDto {

    @Data
    @Schema(description = "Запрос на создание/обновление книги")
    public static class BookRequest {
        @NotBlank(message = "Название не может быть пустым")
        @Size(max = 255)
        @Schema(description = "Название книги", example = "Мастер и Маргарита")
        private String title;

        @NotBlank(message = "Автор не может быть пустым")
        @Size(max = 255)
        @Schema(description = "Автор", example = "Михаил Булгаков")
        private String author;

        @Schema(description = "Жанр", example = "Роман")
        private String genre;

        @Min(value = 0) @Max(value = 2100)
        @Schema(description = "Год издания", example = "1967")
        private Integer year;

        @Schema(description = "Статус чтения", example = "WANT_TO_READ")
        private ReadingStatus status;

        @Min(value = 1) @Max(value = 5)
        @Schema(description = "Оценка от 1 до 5", example = "5")
        private Integer rating;

        @Schema(description = "Заметки о книге", example = "Великолепный роман о добре и зле")
        private String notes;
    }

    @Data
    @Schema(description = "Информация о книге")
    public static class BookResponse {
        @Schema(description = "ID книги")
        private Long id;
        private String title;
        private String author;
        private String genre;
        private Integer year;
        private ReadingStatus status;
        private Integer rating;
        private String notes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
