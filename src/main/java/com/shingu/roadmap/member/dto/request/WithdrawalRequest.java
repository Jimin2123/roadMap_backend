package com.shingu.roadmap.member.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "회원 탈퇴 요청 DTO")
public record WithdrawalRequest(
        @Schema(description = "본인 확인용 현재 비밀번호")
        @NotBlank(message = "비밀번호를 입력해주세요.")
        String password
) {
    /** 요청 본문이 DEBUG 로그에 그대로 남으므로 비밀번호를 가린다. */
    @Override
    public String toString() {
        return "WithdrawalRequest[***]";
    }
}
