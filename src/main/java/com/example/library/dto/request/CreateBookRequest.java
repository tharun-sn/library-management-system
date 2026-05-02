package com.example.library.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateBookRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String author;

    @NotBlank
    private String publician;

    @NotBlank
    private String isbn;

    @Min(0)
    private int totalCopies;

    @Min(0)
    private int availableCopies;

    @AssertTrue(message = "Available copies must be less than or equal to total copies.")
    public boolean isValidCopyCounts() {
        return availableCopies <= totalCopies;
    }

}
