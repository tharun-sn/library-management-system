package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.exception.BusinessRuleViolationException;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.BookRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    @Transactional
    public Book createBook(String title, String author, String publician, String isbn, int totalCopies, int availableCopies) {
        if (bookRepository.existsByIsbn(isbn)) {
            throw new DuplicateResourceException("A book with this ISBN already exists.");
        }
        validateBookCopyCounts(totalCopies, availableCopies);

        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublician(publician);
        book.setIsbn(isbn);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
        return bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public Book getBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found for id: " + bookId));
    }

    @Transactional(readOnly = true)
    public List<Book> searchBooksByTitleOrAuthor(String query) {
        return bookRepository.searchByTitleOrAuthorIgnoreCase(query);
    }

    public void validateBookCopyCounts(int totalCopies, int availableCopies) {
        if (totalCopies < 0 || availableCopies < 0) {
            throw new BusinessRuleViolationException("Book copies cannot be negative.");
        }
        if (availableCopies > totalCopies) {
            throw new BusinessRuleViolationException("Available copies cannot exceed total copies.");
        }
    }
}
