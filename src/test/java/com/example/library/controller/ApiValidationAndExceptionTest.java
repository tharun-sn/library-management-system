package com.example.library.controller;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.library.exception.BusinessRuleViolationException;
import com.example.library.exception.GlobalExceptionHandler;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.service.BookService;
import com.example.library.service.LoanService;
import com.example.library.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {BookController.class, LoanController.class, MemberController.class})
@Import(GlobalExceptionHandler.class)
class ApiValidationAndExceptionTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private LoanService loanService;

    @MockBean
    private MemberService memberService;

    @Test
    void createBook_shouldReturn400_whenRequestBodyInvalid() throws Exception {
        String invalidPayload = """
                {
                  "title": "",
                  "author": "Some Author",
                  "isbn": "A-1",
                  "totalCopies": 1,
                  "availableCopies": 2
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchBooks_shouldReturn400_whenQueryBlank() throws Exception {
        mockMvc.perform(get("/api/books/search").param("q", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnLoan_shouldReturn404_whenLoanNotFound() throws Exception {
        when(loanService.returnBook(anyLong())).thenThrow(new ResourceNotFoundException("Open loan not found"));

        mockMvc.perform(post("/api/loans/return")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loanId\":42}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void borrow_shouldReturn409_whenBusinessRuleFails() throws Exception {
        when(loanService.borrowBook(anyLong(), anyLong(), any())).thenThrow(
                new BusinessRuleViolationException("No available copies."));

        String payload = """
                {
                  "bookId": 1,
                  "memberId": 1,
                  "dueDate": "2099-12-31"
                }
                """;

        mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict());
    }
}
