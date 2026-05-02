package com.example.library.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BorrowBookRequest {

    @NotNull
    private Long bookId;

    @NotNull
    private Long memberId;

    @NotNull
    @FutureOrPresent
    private LocalDate dueDate;
}
