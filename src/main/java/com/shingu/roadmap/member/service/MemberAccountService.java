package com.shingu.roadmap.member.service;

import com.shingu.roadmap.diagnosis.repository.DiagnosisResultRepository;
import com.shingu.roadmap.member.domain.Member;
import com.shingu.roadmap.member.event.MemberWithdrawnEvent;
import com.shingu.roadmap.member.exception.MemberNotFoundException;
import com.shingu.roadmap.member.exception.MemberUpdateException;
import com.shingu.roadmap.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 비밀번호 확인이 필요한 계정 작업(비밀번호 변경, 탈퇴) */
@Service
@RequiredArgsConstructor
public class MemberAccountService {

    private final MemberRepository memberRepository;
    private final DiagnosisResultRepository diagnosisResultRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    /** 비밀번호를 바꾸고 refresh token 을 폐기합니다. 모든 기기에서 다시 로그인해야 합니다. */
    @Transactional
    public void changePassword(Long memberId, String currentPassword, String newPassword) {
        Member member = findVerifiedMember(memberId, currentPassword);
        if (currentPassword.equals(newPassword)) {
            throw new MemberUpdateException("새 비밀번호가 현재 비밀번호와 같습니다.");
        }
        member.getAccount().changePassword(passwordEncoder.encode(newPassword));
        member.updateRefreshToken(null);
    }

    /** 회원과 모든 관련 데이터를 삭제합니다. 복구할 수 없습니다. */
    @Transactional
    public void withdraw(Long memberId, String password) {
        Member member = findVerifiedMember(memberId, password);
        String profileImageUrl = member.getProfile() == null ? null : member.getProfile().getProfileImageUrl();

        // 진단 결과는 회원과 ID 로만 연결되어 있어 cascade 로 지워지지 않는다.
        diagnosisResultRepository.deleteByMemberId(memberId);
        memberRepository.delete(member);

        eventPublisher.publishEvent(new MemberWithdrawnEvent(profileImageUrl));
    }

    // 401 로 응답하면 프론트가 토큰 만료로 보고 재발급을 시도하므로 400 으로 응답한다.
    private Member findVerifiedMember(Long memberId, String password) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        if (!passwordEncoder.matches(password, member.getAccount().getPassword())) {
            throw new MemberUpdateException("현재 비밀번호가 일치하지 않습니다.");
        }
        return member;
    }
}
