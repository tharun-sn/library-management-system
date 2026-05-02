package com.example.library.controller;

import com.example.library.dto.request.CreateMemberRequest;
import com.example.library.dto.response.MemberResponseDTO;
import com.example.library.entity.Member;
import com.example.library.mapper.LibraryMapper;
import com.example.library.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponseDTO createMember(@Valid @RequestBody CreateMemberRequest request) {
        Member member = memberService.createMember(
                request.getName(),
                request.getEmail(),
                request.getMembershipDate(),
                request.getStatus()
        );
        return LibraryMapper.toMemberResponse(member);
    }

    @GetMapping("/{id}")
    public MemberResponseDTO getMember(@PathVariable Long id) {
        return LibraryMapper.toMemberResponse(memberService.getMemberById(id));
    }
}
