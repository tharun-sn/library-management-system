package com.example.library.dto.response;

import java.time.LocalDate;

public record LoanResponseDTO(
        Long id,
        Long bookId,
        Long memberId,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate
) {
}
