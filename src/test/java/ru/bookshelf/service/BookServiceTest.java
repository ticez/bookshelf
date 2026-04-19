package ru.bookshelf.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bookshelf.dto.BookDto;
import ru.bookshelf.entity.Book;
import ru.bookshelf.entity.ReadingStatus;
import ru.bookshelf.entity.User;
import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.repository.BookRepository;
import ru.bookshelf.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты BookService")
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookService bookService;

    private User testUser;
    private Book testBook;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@test.com")
                .password("encoded")
                .build();

        testBook = Book.builder()
                .id(1L)
                .title("Мастер и Маргарита")
                .author("Михаил Булгаков")
                .genre("Роман")
                .year(1967)
                .status(ReadingStatus.READ)
                .rating(5)
                .notes("Великолепная книга")
                .user(testUser)
                .build();
    }

    @Test
    @DisplayName("Получить все книги пользователя")
    void getAllBooks_shouldReturnUserBooks() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookRepository.findByUserId(1L)).thenReturn(List.of(testBook));

        List<BookDto.BookResponse> result = bookService.getAllBooks("testuser");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Мастер и Маргарита");
        assertThat(result.get(0).getAuthor()).isEqualTo("Михаил Булгаков");
    }

    @Test
    @DisplayName("Создать книгу успешно")
    void createBook_shouldSaveAndReturnBook() {
        BookDto.BookRequest request = new BookDto.BookRequest();
        request.setTitle("Война и мир");
        request.setAuthor("Лев Толстой");
        request.setStatus(ReadingStatus.WANT_TO_READ);

        Book saved = Book.builder()
                .id(2L).title("Война и мир").author("Лев Толстой")
                .status(ReadingStatus.WANT_TO_READ).user(testUser).build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookRepository.save(any(Book.class))).thenReturn(saved);

        BookDto.BookResponse result = bookService.createBook("testuser", request);

        assertThat(result.getTitle()).isEqualTo("Война и мир");
        assertThat(result.getId()).isEqualTo(2L);
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    @DisplayName("Получить книгу по ID — книга найдена")
    void getBookById_shouldReturnBook() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(testBook));

        BookDto.BookResponse result = bookService.getBookById("testuser", 1L);

        assertThat(result.getTitle()).isEqualTo("Мастер и Маргарита");
        assertThat(result.getRating()).isEqualTo(5);
    }

    @Test
    @DisplayName("Получить книгу по ID — книга не найдена, бросает исключение")
    void getBookById_whenNotFound_shouldThrowException() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById("testuser", 99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Удалить книгу — успешно")
    void deleteBook_shouldDeleteSuccessfully() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(testBook));

        bookService.deleteBook("testuser", 1L);

        verify(bookRepository, times(1)).delete(testBook);
    }

    @Test
    @DisplayName("Получить книги по статусу")
    void getBooksByStatus_shouldFilterCorrectly() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookRepository.findByUserIdAndStatus(1L, ReadingStatus.READ)).thenReturn(List.of(testBook));

        List<BookDto.BookResponse> result = bookService.getBooksByStatus("testuser", ReadingStatus.READ);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(ReadingStatus.READ);
    }

    @Test
    @DisplayName("Обновить книгу — успешно")
    void updateBook_shouldUpdateFields() {
        BookDto.BookRequest request = new BookDto.BookRequest();
        request.setTitle("Обновлённое название");
        request.setAuthor("Новый автор");
        request.setStatus(ReadingStatus.READING);
        request.setRating(4);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookDto.BookResponse result = bookService.updateBook("testuser", 1L, request);

        assertThat(result.getTitle()).isEqualTo("Обновлённое название");
        assertThat(result.getStatus()).isEqualTo(ReadingStatus.READING);
    }

    @Test
    @DisplayName("Поиск по автору")
    void searchByAuthor_shouldReturnMatchingBooks() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookRepository.findByUserIdAndAuthorContainingIgnoreCase(1L, "Булгаков"))
                .thenReturn(List.of(testBook));

        List<BookDto.BookResponse> result = bookService.searchByAuthor("testuser", "Булгаков");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAuthor()).contains("Булгаков");
    }
}
