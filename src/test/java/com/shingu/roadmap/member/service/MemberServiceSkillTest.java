package com.shingu.roadmap.member.service;

import com.shingu.roadmap.common.domain.Skill;
import com.shingu.roadmap.common.enums.SkillProficiency;
import com.shingu.roadmap.common.repository.SkillRepository;
import com.shingu.roadmap.member.domain.Member;
import com.shingu.roadmap.member.domain.Profile;
import com.shingu.roadmap.member.domain.ProfileSkill;
import com.shingu.roadmap.member.dto.request.ProfileRequest;
import com.shingu.roadmap.member.dto.request.SkillRequest;
import com.shingu.roadmap.member.repository.MemberRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MemberServiceSkillTest {

    @Mock MemberRepository memberRepository;
    @Mock SkillRepository skillRepository;
    @Mock EntityManager entityManager;
    @InjectMocks MemberService memberService;

    @Test
    @DisplayName("대소문자만 다른 기술은 이미 있는 것을 쓰고 새로 만들지 않는다")
    void reusesSkillIgnoringCase() {
        Skill excel = Skill.builder().name("excel").build();
        ReflectionTestUtils.setField(excel, "id", 1L);
        when(skillRepository.findAllByNameIn(any())).thenReturn(List.of(excel));
        when(skillRepository.saveAll(any())).thenAnswer(call -> {
            assertThat((Iterable<?>) call.getArgument(0)).isEmpty();
            return List.of();
        });
        Profile profile = Profile.createProfile();
        ReflectionTestUtils.setField(profile, "id", 1L);
        Member member = mock(Member.class, RETURNS_DEEP_STUBS);
        when(member.getProfile()).thenReturn(profile);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        Set<SkillRequest> skills = new LinkedHashSet<>(List.of(
                new SkillRequest("Excel", SkillProficiency.ADVANCED),
                new SkillRequest("EXCEL ", SkillProficiency.BEGINNER)));
        memberService.updateProfile(1L, new ProfileRequest(null, null, null, null, skills, null), null);

        assertThat(profile.getProfileSkills()).singleElement()
                .extracting(ProfileSkill::getSkill).isSameAs(excel);
    }
}
