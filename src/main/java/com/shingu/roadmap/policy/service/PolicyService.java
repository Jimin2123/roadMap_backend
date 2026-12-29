package com.shingu.roadmap.policy.service;

import com.shingu.roadmap.apis.youthPolicy.dto.response.YouthPolicyListResponse;
import com.shingu.roadmap.apis.youthPolicy.service.YouthPolicyService;
import com.shingu.roadmap.member.domain.Address;
import com.shingu.roadmap.member.domain.Member;
import com.shingu.roadmap.member.exception.MemberNotFoundException;
import com.shingu.roadmap.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PolicyService {
  private final YouthPolicyService youthPolicyService;
  private final MemberRepository memberRepository;

  private static final String NATIONWIDE = null;

  public YouthPolicyListResponse getYouthPolicyList(int page, int size) {
    return youthPolicyService.getAllYouthPolicies(page, size, NATIONWIDE);
  }

  public YouthPolicyListResponse getYouthPolicyListByUserInfo(Long memberId, int page, int size) {
    Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new MemberNotFoundException(memberId));
    Address address = member.getAddress();
    String sigunguCode = address == null ? NATIONWIDE : address.getSigunguCode();

    YouthPolicyListResponse response = youthPolicyService.getAllYouthPolicies(page, size, sigunguCode);
    // 전국 대상 정책은 모든 지역에 포함되므로, 0건이면 행정구역 개편으로 폐지된 코드다.
    if (sigunguCode != null && response.result().pagging().totCount() == 0) {
      return youthPolicyService.getAllYouthPolicies(page, size, NATIONWIDE);
    }
    return response;
  }
}
