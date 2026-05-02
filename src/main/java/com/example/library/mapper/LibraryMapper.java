package com.example.library.mapper;

import com.example.library.dto.response.BookResponseDTO;
import com.example.library.dto.response.LoanResponseDTO;
import com.example.library.dto.response.MemberResponseDTO;
import com.example.library.entity.Book;
import com.example.library.entity.Loan;
import com.example.library.entity.Member;

public final class LibraryMapper {

    private LibraryMapper() {
    }

    public static BookResponseDTO toBookResponse(Book book) {
        return new BookResponseDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublician(),
                book.getIsbn(),
                book.getTotalCopies(),
                book.getAvailableCopies()
        );
    }

    public static MemberResponseDTO toMemberResponse(Member member) {
        return new MemberResponseDTO(
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getMembershipDate(),
                member.getStatus()
        );
    }

    public static LoanResponseDTO toLoanResponse(Loan loan) {
        return new LoanResponseDTO(
                loan.getId(),
                loan.getBook().getId(),
                loan.getMember().getId(),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnDate()
        );
    }
}
