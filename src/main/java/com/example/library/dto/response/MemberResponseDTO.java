package com.example.library.dto.response;

import com.example.library.entity.MemberStatus;
import java.time.LocalDate;

public record MemberResponseDTO(
        Long id,
        String name,
        String email,
        LocalDate membershipDate,
        MemberStatus status
) {
}
