package com.shingu.roadmap.policy.service;

import com.shingu.roadmap.apis.youthPolicy.service.YouthPolicyService;
import com.shingu.roadmap.member.domain.Address;
import com.shingu.roadmap.member.domain.Member;
import com.shingu.roadmap.member.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PolicyServiceTest {

    private final YouthPolicyService youthPolicyService = mock(YouthPolicyService.class);
    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final PolicyService policyService = new PolicyService(youthPolicyService, memberRepository);

    @Test
    @DisplayName("주소가 없는 회원에게는 전국 정책을 보여준다")
    void fallsBackToNationwideWithoutAddress() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(mock(Member.class)));

        policyService.getYouthPolicyListByUserInfo(1L, 1, 20);

        verify(youthPolicyService).getAllYouthPolicies(1, 20, 0);
    }

    @Test
    @DisplayName("우편번호가 비어 있어도 전국 정책을 보여준다")
    void fallsBackToNationwideWithBlankZonecode() {
        Member member = mock(Member.class);
        when(member.getAddress()).thenReturn(Address.builder().zonecode("").build());
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        policyService.getYouthPolicyListByUserInfo(1L, 1, 20);

        verify(youthPolicyService).getAllYouthPolicies(1, 20, 0);
    }
}
