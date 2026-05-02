package com.example.library.controller;

import com.example.library.dto.request.BorrowBookRequest;
import com.example.library.dto.request.ReturnBookRequest;
import com.example.library.dto.response.LoanResponseDTO;
import com.example.library.entity.Loan;
import com.example.library.mapper.LibraryMapper;
import com.example.library.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/borrow")
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponseDTO borrowBook(@Valid @RequestBody BorrowBookRequest request) {
        Loan loan = loanService.borrowBook(request.getBookId(), request.getMemberId(), request.getDueDate());
        return LibraryMapper.toLoanResponse(loan);
    }

    @PostMapping("/return")
    public LoanResponseDTO returnBook(@Valid @RequestBody ReturnBookRequest request) {
        Loan loan = loanService.returnBook(request.getLoanId());
        return LibraryMapper.toLoanResponse(loan);
    }
}
