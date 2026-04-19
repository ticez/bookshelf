package ru.bookshelf.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.bookshelf.dto.BookDto;
import ru.bookshelf.entity.ReadingStatus;
import ru.bookshelf.service.BookService;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Книги", description = "Управление личной библиотекой книг")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Получить все книги пользователя")
    public ResponseEntity<List<BookDto.BookResponse>> getAllBooks(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) ReadingStatus status) {
        if (status != null) {
            return ResponseEntity.ok(bookService.getBooksByStatus(userDetails.getUsername(), status));
        }
        return ResponseEntity.ok(bookService.getAllBooks(userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить книгу по ID")
    public ResponseEntity<BookDto.BookResponse> getBook(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(userDetails.getUsername(), id));
    }

    @PostMapping
    @Operation(summary = "Добавить книгу")
    public ResponseEntity<BookDto.BookResponse> createBook(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody BookDto.BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookService.createBook(userDetails.getUsername(), request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить книгу")
    public ResponseEntity<BookDto.BookResponse> updateBook(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody BookDto.BookRequest request) {
        return ResponseEntity.ok(bookService.updateBook(userDetails.getUsername(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить книгу")
    public ResponseEntity<Void> deleteBook(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        bookService.deleteBook(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Поиск книг по автору или названию")
    public ResponseEntity<List<BookDto.BookResponse>> search(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String title) {
        if (author != null) {
            return ResponseEntity.ok(bookService.searchByAuthor(userDetails.getUsername(), author));
        }
        if (title != null) {
            return ResponseEntity.ok(bookService.searchByTitle(userDetails.getUsername(), title));
        }
        return ResponseEntity.ok(bookService.getAllBooks(userDetails.getUsername()));
    }
}
