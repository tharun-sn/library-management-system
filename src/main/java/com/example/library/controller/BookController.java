package com.example.library.controller;

import com.example.library.dto.request.CreateBookRequest;
import com.example.library.dto.response.BookResponseDTO;
import com.example.library.entity.Book;
import com.example.library.mapper.LibraryMapper;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponseDTO createBook(@Valid @RequestBody CreateBookRequest request) {
        Book book = bookService.createBook(
                request.getTitle(),
                request.getAuthor(),
                request.getPublician(),
                request.getIsbn(),
                request.getTotalCopies(),
                request.getAvailableCopies()
        );
        return LibraryMapper.toBookResponse(book);
    }

    @GetMapping("/{id}")
    public BookResponseDTO getBook(@PathVariable Long id) {
        return LibraryMapper.toBookResponse(bookService.getBookById(id));
    }

    @GetMapping("/search")
    public List<BookResponseDTO> searchBooks(@RequestParam("q") @NotBlank String query) {
        return bookService.searchBooksByTitleOrAuthor(query)
                .stream()
                .map(LibraryMapper::toBookResponse)
                .toList();
    }
}
