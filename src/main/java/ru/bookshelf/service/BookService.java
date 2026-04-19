package ru.bookshelf.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bookshelf.dto.BookDto;
import ru.bookshelf.entity.Book;
import ru.bookshelf.entity.ReadingStatus;
import ru.bookshelf.entity.User;
import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.repository.BookRepository;
import ru.bookshelf.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public List<BookDto.BookResponse> getAllBooks(String username) {
        User user = getUser(username);
        return bookRepository.findByUserId(user.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<BookDto.BookResponse> getBooksByStatus(String username, ReadingStatus status) {
        User user = getUser(username);
        return bookRepository.findByUserIdAndStatus(user.getId(), status).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public BookDto.BookResponse getBookById(String username, Long bookId) {
        User user = getUser(username);
        Book book = bookRepository.findByIdAndUserId(bookId, user.getId())
                .orElseThrow(() -> new BookNotFoundException(bookId));
        return toResponse(book);
    }

    public BookDto.BookResponse createBook(String username, BookDto.BookRequest request) {
        User user = getUser(username);
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .genre(request.getGenre())
                .year(request.getYear())
                .status(request.getStatus() != null ? request.getStatus() : ReadingStatus.WANT_TO_READ)
                .rating(request.getRating())
                .notes(request.getNotes())
                .user(user)
                .build();
        return toResponse(bookRepository.save(book));
    }

    public BookDto.BookResponse updateBook(String username, Long bookId, BookDto.BookRequest request) {
        User user = getUser(username);
        Book book = bookRepository.findByIdAndUserId(bookId, user.getId())
                .orElseThrow(() -> new BookNotFoundException(bookId));

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setGenre(request.getGenre());
        book.setYear(request.getYear());
        if (request.getStatus() != null) book.setStatus(request.getStatus());
        book.setRating(request.getRating());
        book.setNotes(request.getNotes());

        return toResponse(bookRepository.save(book));
    }

    public void deleteBook(String username, Long bookId) {
        User user = getUser(username);
        Book book = bookRepository.findByIdAndUserId(bookId, user.getId())
                .orElseThrow(() -> new BookNotFoundException(bookId));
        bookRepository.delete(book);
    }

    public List<BookDto.BookResponse> searchByAuthor(String username, String author) {
        User user = getUser(username);
        return bookRepository.findByUserIdAndAuthorContainingIgnoreCase(user.getId(), author).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<BookDto.BookResponse> searchByTitle(String username, String title) {
        User user = getUser(username);
        return bookRepository.findByUserIdAndTitleContainingIgnoreCase(user.getId(), title).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }

    private BookDto.BookResponse toResponse(Book book) {
        BookDto.BookResponse resp = new BookDto.BookResponse();
        resp.setId(book.getId());
        resp.setTitle(book.getTitle());
        resp.setAuthor(book.getAuthor());
        resp.setGenre(book.getGenre());
        resp.setYear(book.getYear());
        resp.setStatus(book.getStatus());
        resp.setRating(book.getRating());
        resp.setNotes(book.getNotes());
        resp.setCreatedAt(book.getCreatedAt());
        resp.setUpdatedAt(book.getUpdatedAt());
        return resp;
    }
}
