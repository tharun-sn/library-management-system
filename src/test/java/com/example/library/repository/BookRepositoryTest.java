package com.example.library.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.library.entity.Book;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        Book b1 = new Book();
        b1.setTitle("The Pragmatic Programmer");
        b1.setAuthor("Andrew Hunt");
        b1.setPublician("Addison-Wesley");
        b1.setIsbn("ISBN-001");
        b1.setTotalCopies(10);
        b1.setAvailableCopies(8);

        Book b2 = new Book();
        b2.setTitle("Clean Architecture");
        b2.setAuthor("Robert Martin");
        b2.setPublician("Pearson");
        b2.setIsbn("ISBN-002");
        b2.setTotalCopies(5);
        b2.setAvailableCopies(5);

        bookRepository.saveAll(List.of(b1, b2));
    }

    @Test
    void search_shouldMatchTitle_caseInsensitive() {
        List<Book> results = bookRepository.searchByTitleOrAuthorIgnoreCase("pragMATIC");
        assertEquals(1, results.size());
        assertEquals("ISBN-001", results.get(0).getIsbn());
    }

    @Test
    void search_shouldMatchAuthor_caseInsensitive() {
        List<Book> results = bookRepository.searchByTitleOrAuthorIgnoreCase("rObErT");
        assertEquals(1, results.size());
        assertEquals("ISBN-002", results.get(0).getIsbn());
    }

    @Test
    void search_shouldUseOrBehavior_betweenTitleAndAuthor() {
        List<Book> results = bookRepository.searchByTitleOrAuthorIgnoreCase("andrew");
        assertTrue(results.stream().anyMatch(book -> "ISBN-001".equals(book.getIsbn())));
    }
}
