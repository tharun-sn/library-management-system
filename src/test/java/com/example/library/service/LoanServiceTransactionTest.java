package com.example.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.library.entity.Book;
import com.example.library.entity.Member;
import com.example.library.entity.MemberStatus;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class LoanServiceTransactionTest {

    @Autowired
    private LoanService loanService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LoanRepository loanRepository;

    private Book book;
    private Member member;

    @BeforeEach
    void setUp() {
        loanRepository.deleteAll();
        memberRepository.deleteAll();
        bookRepository.deleteAll();

        book = new Book();
        book.setTitle("Domain-Driven Design");
        book.setAuthor("Eric Evans");
        book.setPublician("Addison-Wesley");
        book.setIsbn("ISBN-TX-001");
        book.setTotalCopies(4);
        book.setAvailableCopies(4);
        book = bookRepository.save(book);

        member = new Member();
        member.setName("Transactional Tester");
        member.setEmail("tx@example.com");
        member.setMembershipDate(LocalDate.now().minusDays(3));
        member.setStatus(MemberStatus.ACTIVE);
        member = memberRepository.save(member);
    }

    @Test
    void borrow_shouldCommitBothLoanAndBookUpdate_whenSuccessful() {
        loanService.borrowBook(book.getId(), member.getId(), LocalDate.now().plusDays(7));

        Book reloaded = bookRepository.findById(book.getId()).orElseThrow();
        assertEquals(3, reloaded.getAvailableCopies());
        assertEquals(1, loanRepository.findAll().size());
    }

    @Test
    void borrow_shouldRollbackBookUpdate_whenLoanSaveFails() {
        assertThrows(Exception.class, () -> loanService.borrowBook(book.getId(), member.getId(), null));

        Book reloaded = bookRepository.findById(book.getId()).orElseThrow();
        assertEquals(4, reloaded.getAvailableCopies());
        assertEquals(0, loanRepository.findAll().size());
    }
}
