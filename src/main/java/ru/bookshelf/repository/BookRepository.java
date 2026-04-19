package ru.bookshelf.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bookshelf.entity.Book;
import ru.bookshelf.entity.ReadingStatus;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByUserId(Long userId);
    List<Book> findByUserIdAndStatus(Long userId, ReadingStatus status);
    Optional<Book> findByIdAndUserId(Long id, Long userId);
    List<Book> findByUserIdAndAuthorContainingIgnoreCase(Long userId, String author);
    List<Book> findByUserIdAndTitleContainingIgnoreCase(Long userId, String title);
}
