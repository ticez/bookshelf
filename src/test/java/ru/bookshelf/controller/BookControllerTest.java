package ru.bookshelf.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.bookshelf.config.SecurityConfig;
import ru.bookshelf.dto.BookDto;
import ru.bookshelf.entity.ReadingStatus;
import ru.bookshelf.repository.UserRepository;
import ru.bookshelf.security.JwtAuthFilter;
import ru.bookshelf.security.JwtUtil;
import ru.bookshelf.service.BookService;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, JwtUtil.class})
@DisplayName("Интеграционные тесты BookController")
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    @MockBean
    private UserRepository userRepository;

    private BookDto.BookResponse makeBookResponse(Long id, String title, String author) {
        BookDto.BookResponse r = new BookDto.BookResponse();
        r.setId(id);
        r.setTitle(title);
        r.setAuthor(author);
        r.setStatus(ReadingStatus.READ);
        return r;
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("GET /api/books — возвращает список книг")
    void getAllBooks_shouldReturn200() throws Exception {
        when(bookService.getAllBooks("testuser"))
                .thenReturn(List.of(makeBookResponse(1L, "Мастер и Маргарита", "Булгаков")));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Мастер и Маргарита"))
                .andExpect(jsonPath("$[0].author").value("Булгаков"));
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("POST /api/books — создаёт книгу, возвращает 201")
    void createBook_shouldReturn201() throws Exception {
        BookDto.BookRequest request = new BookDto.BookRequest();
        request.setTitle("Преступление и наказание");
        request.setAuthor("Достоевский");

        BookDto.BookResponse response = makeBookResponse(2L, "Преступление и наказание", "Достоевский");
        when(bookService.createBook(eq("testuser"), any())).thenReturn(response);

        mockMvc.perform(post("/api/books")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    @DisplayName("GET /api/books без авторизации — доступ запрещён")
    void getAllBooks_withoutAuth_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("DELETE /api/books/{id} — возвращает 204")
    void deleteBook_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/books/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}
