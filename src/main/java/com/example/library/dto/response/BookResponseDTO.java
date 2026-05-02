package com.example.library.dto.response;

public record BookResponseDTO(
        Long id,
        String title,
        String author,
        String publician,
        String isbn,
        int totalCopies,
        int availableCopies
) {
}
