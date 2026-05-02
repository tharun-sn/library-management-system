package com.example.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.library.entity.Book;
import com.example.library.entity.Loan;
import com.example.library.entity.Member;
import com.example.library.entity.MemberStatus;
import com.example.library.exception.BusinessRuleViolationException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private LoanService loanService;

    private Book book;
    private Member activeMember;
    private Member frozenMember;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setTitle("Clean Code");
        book.setAuthor("Robert Martin");
        book.setPublician("Prentice Hall");
        book.setIsbn("ISBN-123");
        book.setTotalCopies(3);
        book.setAvailableCopies(2);

        activeMember = new Member();
        activeMember.setName("Alice");
        activeMember.setEmail("alice@example.com");
        activeMember.setMembershipDate(LocalDate.now().minusDays(1));
        activeMember.setStatus(MemberStatus.ACTIVE);

        frozenMember = new Member();
        frozenMember.setName("Bob");
        frozenMember.setEmail("bob@example.com");
        frozenMember.setMembershipDate(LocalDate.now().minusDays(1));
        frozenMember.setStatus(MemberStatus.FROZEN);
    }

    @Test
    void borrowBook_shouldSucceed_whenMemberIsActiveAndBookIsAvailable() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(activeMember));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan result = loanService.borrowBook(1L, 1L, LocalDate.now().plusDays(7));

        assertEquals(1, result.getBook().getAvailableCopies());
        assertNotNull(result.getLoanDate());
        verify(bookRepository).save(book);
        verify(loanRepository).saveAndFlush(any(Loan.class));
    }

    @Test
    void borrowBook_shouldFail_whenMemberIsFrozenAndBookCountUnchanged() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(frozenMember));

        assertThrows(BusinessRuleViolationException.class,
                () -> loanService.borrowBook(1L, 1L, LocalDate.now().plusDays(7)));

        assertEquals(2, book.getAvailableCopies());
        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).saveAndFlush(any(Loan.class));
    }

    @Test
    void borrowBook_shouldFail_whenNoAvailableCopies() {
        book.setAvailableCopies(0);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(activeMember));

        assertThrows(BusinessRuleViolationException.class,
                () -> loanService.borrowBook(1L, 1L, LocalDate.now().plusDays(7)));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void returnBook_shouldSucceed_whenLoanIsOpen() {
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setMember(activeMember);
        loan.setLoanDate(LocalDate.now().minusDays(1));
        loan.setDueDate(LocalDate.now().plusDays(5));
        loan.setReturnDate(null);

        when(loanRepository.findByIdAndReturnDateIsNull(1L)).thenReturn(Optional.of(loan));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan result = loanService.returnBook(1L);

        assertNotNull(result.getReturnDate());
        assertEquals(3, result.getBook().getAvailableCopies());
    }

    @Test
    void returnBook_shouldFail_whenLoanIsNotOpenOrMissing() {
        when(loanRepository.findByIdAndReturnDateIsNull(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loanService.returnBook(999L));
        verify(bookRepository, never()).save(any(Book.class));
    }
}
