package org.example.cloudbackend.member.service;


import lombok.RequiredArgsConstructor;
import org.example.cloudbackend.member.dto.CreateMemberRequest;
import org.example.cloudbackend.member.dto.CreateMemberResponse;
import org.example.cloudbackend.member.entity.Member;
import org.example.cloudbackend.member.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;

    @Transactional
    public CreateMemberResponse createMember(CreateMemberRequest request){
        Member member = new Member(
                request.getName(),
                request.getAge(),
                request.getMbti()
        );
        Member saved = memberRepository.save(member);
        return new CreateMemberResponse(
                saved.getId(),
                saved.getName(),
                saved.getAge(),
                saved.getMbti()
        );
    }
}
