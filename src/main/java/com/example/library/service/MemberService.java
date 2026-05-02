package com.example.library.service;

import com.example.library.entity.Member;
import com.example.library.entity.MemberStatus;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.MemberRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional
    public Member createMember(String name, String email, LocalDate membershipDate, MemberStatus status) {
        if (memberRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("A member with this email already exists.");
        }

        Member member = new Member();
        member.setName(name);
        member.setEmail(email);
        member.setMembershipDate(membershipDate);
        member.setStatus(status);
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public Member getMemberById(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found for id: " + memberId));
    }
}
