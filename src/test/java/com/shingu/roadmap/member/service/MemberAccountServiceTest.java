package com.shingu.roadmap.member.service;

import com.shingu.roadmap.auth.domain.Account;
import com.shingu.roadmap.auth.domain.RefreshToken;
import com.shingu.roadmap.diagnosis.repository.DiagnosisResultRepository;
import com.shingu.roadmap.member.domain.Member;
import com.shingu.roadmap.member.exception.MemberUpdateException;
import com.shingu.roadmap.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MemberAccountServiceTest {

    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final DiagnosisResultRepository diagnosisResultRepository = mock(DiagnosisResultRepository.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final MemberAccountService service = new MemberAccountService(
            memberRepository, diagnosisResultRepository, encoder, mock(ApplicationEventPublisher.class));
    private Member member;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .id(1L)
                .account(Account.builder().password(encoder.encode("current-pw")).build())
                .refreshToken(RefreshToken.builder().token("token").build())
                .build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
    }

    @Test
    @DisplayName("비밀번호를 바꾸면 해시로 저장하고 기존 로그인을 끊는다")
    void changesPasswordAndRevokesSession() {
        service.changePassword(1L, "current-pw", "new-password");

        assertThat(encoder.matches("new-password", member.getAccount().getPassword())).isTrue();
        assertThat(member.getRefreshToken()).isNull();
    }

    @Test
    @DisplayName("현재 비밀번호가 틀리면 아무것도 바꾸지 않는다")
    void rejectsWrongCurrentPassword() {
        assertThatThrownBy(() -> service.changePassword(1L, "wrong", "new-password"))
                .isInstanceOf(MemberUpdateException.class);

        assertThat(encoder.matches("current-pw", member.getAccount().getPassword())).isTrue();
        assertThat(member.getRefreshToken()).isNotNull();
    }

    @Test
    @DisplayName("탈퇴하면 진단 결과와 회원을 모두 삭제한다")
    void deletesMemberAndDiagnoses() {
        service.withdraw(1L, "current-pw");

        verify(diagnosisResultRepository).deleteByMemberId(1L);
        verify(memberRepository).delete(member);
    }

    @Test
    @DisplayName("비밀번호가 틀리면 탈퇴하지 않는다")
    void rejectsWithdrawalWithWrongPassword() {
        assertThatThrownBy(() -> service.withdraw(1L, "wrong")).isInstanceOf(MemberUpdateException.class);

        verifyNoInteractions(diagnosisResultRepository);
        verify(memberRepository, never()).delete(any());
    }
}
