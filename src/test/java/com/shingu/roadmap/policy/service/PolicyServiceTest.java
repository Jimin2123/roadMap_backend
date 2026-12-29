package com.shingu.roadmap.policy.service;

import com.shingu.roadmap.apis.youthPolicy.dto.response.YouthPolicyListResponse;
import com.shingu.roadmap.apis.youthPolicy.dto.response.YouthPolicyListResponse.PaggingResponse;
import com.shingu.roadmap.apis.youthPolicy.dto.response.YouthPolicyListResponse.ResultResponse;
import com.shingu.roadmap.apis.youthPolicy.service.YouthPolicyService;
import com.shingu.roadmap.member.domain.Address;
import com.shingu.roadmap.member.domain.Member;
import com.shingu.roadmap.member.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PolicyServiceTest {

    private final YouthPolicyService youthPolicyService = mock(YouthPolicyService.class);
    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final PolicyService policyService = new PolicyService(youthPolicyService, memberRepository);

    private final YouthPolicyListResponse nationwide = responseWithTotal(4170);

    @Test
    @DisplayName("우편번호가 아니라 시군구 코드로 정책을 조회한다")
    void usesSigunguCode() {
        YouthPolicyListResponse gangnam = responseWithTotal(823);
        givenAddress(Address.builder().zonecode("06236").sigunguCode("11680").build());
        when(youthPolicyService.getAllYouthPolicies(1, 20, "11680")).thenReturn(gangnam);

        assertThat(policyService.getYouthPolicyListByUserInfo(1L, 1, 20)).isSameAs(gangnam);
    }

    @Test
    @DisplayName("주소가 없는 회원에게는 전국 정책을 보여준다")
    void fallsBackToNationwideWithoutAddress() {
        givenAddress(null);
        when(youthPolicyService.getAllYouthPolicies(1, 20, null)).thenReturn(nationwide);

        assertThat(policyService.getYouthPolicyListByUserInfo(1L, 1, 20)).isSameAs(nationwide);
    }

    @Test
    @DisplayName("시군구 코드 저장 전에 등록한 주소면 전국 정책을 보여준다")
    void fallsBackToNationwideForOldAddress() {
        givenAddress(Address.builder().zonecode("06236").build());
        when(youthPolicyService.getAllYouthPolicies(1, 20, null)).thenReturn(nationwide);

        assertThat(policyService.getYouthPolicyListByUserInfo(1L, 1, 20)).isSameAs(nationwide);
    }

    @Test
    @DisplayName("행정구역 개편으로 폐지된 코드면 전국 정책을 보여준다")
    void fallsBackToNationwideForAbolishedCode() {
        givenAddress(Address.builder().sigunguCode("29170").build());
        when(youthPolicyService.getAllYouthPolicies(1, 20, "29170")).thenReturn(responseWithTotal(0));
        when(youthPolicyService.getAllYouthPolicies(1, 20, null)).thenReturn(nationwide);

        assertThat(policyService.getYouthPolicyListByUserInfo(1L, 1, 20)).isSameAs(nationwide);
    }

    private void givenAddress(Address address) {
        Member member = mock(Member.class);
        when(member.getAddress()).thenReturn(address);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
    }

    private static YouthPolicyListResponse responseWithTotal(int total) {
        return new YouthPolicyListResponse(200, "ok", new ResultResponse(new PaggingResponse(1, 20, total), List.of()));
    }
}
