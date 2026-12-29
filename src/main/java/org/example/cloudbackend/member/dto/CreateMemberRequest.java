package org.example.cloudbackend.member.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import org.example.cloudbackend.member.enums.MemberMbti;

@Getter
public class CreateMemberRequest {

    @NotBlank(message = "이름을 입력하세요.")
    private String name;
    @NotNull(message = "나이를 입력하세요.")
    @Min(value = 1)
    private Integer age;
    @NotNull(message = "mbti 를 입력하세요.")
    private MemberMbti mbti;

}
