package com.shingu.roadmap.member.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "비밀번호 변경 요청 DTO")
public record PasswordChangeRequest(
        @Schema(description = "현재 비밀번호")
        @NotBlank(message = "현재 비밀번호를 입력해주세요.")
        String currentPassword,

        @Schema(description = "새 비밀번호 (8~16자)")
        @NotBlank(message = "새 비밀번호를 입력해주세요.")
        @Size(min = 8, max = 16, message = "비밀번호는 8~16자여야 합니다.")
        String newPassword
) {
    /** 요청 본문이 DEBUG 로그에 그대로 남으므로 비밀번호를 가린다. */
    @Override
    public String toString() {
        return "PasswordChangeRequest[***]";
    }
}
