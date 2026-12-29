package org.example.cloudbackend.member.service;


import lombok.RequiredArgsConstructor;
import org.example.cloudbackend.global.exception.CustomException;
import org.example.cloudbackend.global.exception.ErrorCode;
import org.example.cloudbackend.member.dto.CreateMemberRequest;
import org.example.cloudbackend.member.dto.CreateMemberResponse;
import org.example.cloudbackend.member.dto.GetMemberResponse;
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

    @Transactional(readOnly = true)
    public GetMemberResponse getOneMember(Long id){
        Member member = memberRepository.findById(id).orElseThrow(
                ()->new CustomException(ErrorCode.MEMBER_NOT_FOUND)
        );
        return new GetMemberResponse(
                member.getId(),
                member.getName(),
                member.getAge(),
                member.getMbti()
        );
    }
}
