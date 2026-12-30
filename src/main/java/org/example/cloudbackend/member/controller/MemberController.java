package org.example.cloudbackend.member.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.cloudbackend.member.dto.CreateMemberRequest;
import org.example.cloudbackend.member.dto.CreateMemberResponse;
import org.example.cloudbackend.member.dto.GetMemberResponse;
import org.example.cloudbackend.member.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Slf4j
public class MemberController {
    private final MemberService memberService;

    @PostMapping("/api/members")
    public ResponseEntity<CreateMemberResponse> createMember(@Valid @RequestBody CreateMemberRequest request){
        log.info("[API - LOG] POST /api/members");
        CreateMemberResponse response = memberService.createMember(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/members/{id}")
    public ResponseEntity<GetMemberResponse> getMember(@PathVariable Long id){
        log.info("[API - LOG] GET /api/members/{}",id);
        GetMemberResponse response = memberService.getOneMember(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
