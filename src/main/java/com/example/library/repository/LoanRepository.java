package com.example.library.repository;

import com.example.library.entity.Loan;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByIdAndReturnDateIsNull(Long id);
}
