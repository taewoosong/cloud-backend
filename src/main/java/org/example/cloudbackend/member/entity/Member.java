package org.example.cloudbackend.member.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.cloudbackend.member.enums.MemberMbti;

@Getter
@Entity
@Table(name = "members")
@NoArgsConstructor
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int age;
    @Enumerated(EnumType.STRING)
    private MemberMbti mbti;

    public Member(String name, int age, MemberMbti mbti) {
        this.name = name;
        this.age = age;
        this.mbti = mbti;
    }

}
