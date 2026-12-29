package com.shingu.roadmap.member.controller;

import com.shingu.roadmap.auth.controller.AuthController;
import com.shingu.roadmap.member.dto.request.MemberRequest;
import com.shingu.roadmap.member.dto.request.PasswordChangeRequest;
import com.shingu.roadmap.member.dto.request.ProfileRequest;
import com.shingu.roadmap.member.dto.request.ProfileUpdateRequest;
import com.shingu.roadmap.member.dto.request.WithdrawalRequest;
import com.shingu.roadmap.member.dto.response.MemberResponse;
import com.shingu.roadmap.member.dto.response.ProfileResponse;
import com.shingu.roadmap.member.service.MemberAccountService;
import com.shingu.roadmap.member.service.MemberService;
import com.shingu.roadmap.security.model.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class MemberController implements MemberControllerSwagger {
    private final MemberService memberService;
    private final MemberAccountService memberAccountService;

    @Override
    @PostMapping("/api/v1/member")
    public ResponseEntity<MemberResponse> signUp(
            @Valid @RequestBody MemberRequest memberRequest
    ) {
        MemberResponse response = memberService.signUp(memberRequest);
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping("/api/v1/member")
    public ResponseEntity<MemberResponse> getMember(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Long memberId = userDetails.getMemberId();

        MemberResponse response = memberService.getMember(memberId);
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping("/api/v1/member/profile")
    public ResponseEntity<ProfileResponse> getProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails

    ) {
        Long memberId = userDetails.getMemberId();

        ProfileResponse response =  memberService.getProfile(memberId);
        return ResponseEntity.ok(response);
    }

    @Override
    @PutMapping("/api/v1/member/profile")
    public ResponseEntity<ProfileResponse> updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ProfileUpdateRequest request
    ) {
        Long memberId = userDetails.getMemberId();

        ProfileResponse response = memberService.updateProfileOnly(memberId, request);
        return ResponseEntity.ok(response);
    }

    @Override
    @PutMapping("/api/v1/member/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody PasswordChangeRequest request
    ) {
        memberAccountService.changePassword(
                userDetails.getMemberId(), request.currentPassword(), request.newPassword());
        return noContentWithExpiredSession();
    }

    // DELETE 요청의 본문은 프록시가 버릴 수 있어, 비밀번호를 받는 탈퇴는 POST 를 사용한다.
    @Override
    @PostMapping("/api/v1/member/withdrawal")
    public ResponseEntity<Void> withdraw(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody WithdrawalRequest request
    ) {
        memberAccountService.withdraw(userDetails.getMemberId(), request.password());
        return noContentWithExpiredSession();
    }

    private ResponseEntity<Void> noContentWithExpiredSession() {
        ResponseCookie expired = ResponseCookie.from(AuthController.REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, expired.toString()).build();
    }
}
