package org.example.cloudbackend.member.dto;

import lombok.Getter;
import org.example.cloudbackend.member.enums.MemberMbti;

@Getter
public class CreateMemberResponse {
    private final Long id;
    private final String name;
    private final Integer age;
    private final MemberMbti mbti;

    public CreateMemberResponse(Long id, String name, Integer age, MemberMbti mbti) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.mbti = mbti;
    }
}
