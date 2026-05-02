package com.example.library.service;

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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public Loan borrowBook(Long bookId, Long memberId, LocalDate dueDate) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found for id: " + bookId));
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found for id: " + memberId));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Frozen members cannot borrow books.");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleViolationException("No available copies for this book.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        if (book.getAvailableCopies() < 0) {
            throw new BusinessRuleViolationException("Book available copies cannot be negative.");
        }
        bookRepository.save(book);

        Loan loan = new Loan();
        loan.setBook(book);
        loan.setMember(member);
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(dueDate);
        loan.setReturnDate(null);
        return loanRepository.saveAndFlush(loan);
    }

    @Transactional
    public Loan returnBook(Long loanId) {
        Loan loan = loanRepository.findByIdAndReturnDateIsNull(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Open loan not found for id: " + loanId));

        Book book = loan.getBook();
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new BusinessRuleViolationException("Available copies cannot exceed total copies.");
        }

        loan.setReturnDate(LocalDate.now());
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);
        return loanRepository.save(loan);
    }
}
