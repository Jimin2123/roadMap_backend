package com.shingu.roadmap.member.domain;

import com.shingu.roadmap.common.domain.Skill;
import com.shingu.roadmap.common.enums.SkillProficiency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProfileSkillTest {

    @Test
    @DisplayName("아직 저장되지 않은 프로필에도 서로 다른 기술을 모두 담는다")
    void keepsEveryDistinctSkill() {
        Profile profile = Profile.createProfile();

        profile.addSkill(ProfileSkill.of(profile, Skill.builder().id(1L).name("Java").build(), SkillProficiency.BEGINNER));
        profile.addSkill(ProfileSkill.of(profile, Skill.builder().id(2L).name("React").build(), SkillProficiency.ADVANCED));

        assertThat(profile.getProfileSkills()).hasSize(2);
    }
}
