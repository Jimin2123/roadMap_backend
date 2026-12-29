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

  private static final int NATIONWIDE = 0;

  public YouthPolicyListResponse getYouthPolicyList(int page, int size) {
    return youthPolicyService.getAllYouthPolicies(page, size, NATIONWIDE);
  }

  public YouthPolicyListResponse getYouthPolicyListByUserInfo(Long memberId, int page, int size) {
    Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new MemberNotFoundException(memberId));
    return youthPolicyService.getAllYouthPolicies(page, size, resolveZoneCode(member.getAddress()));
  }

  /** 주소는 선택 입력이므로, 우편번호가 없으면 전국 정책을 조회한다. */
  private int resolveZoneCode(Address address) {
    String zonecode = address == null ? null : address.getZonecode();
    return zonecode != null && zonecode.matches("\\d{5}") ? Integer.parseInt(zonecode) : NATIONWIDE;
  }
}
