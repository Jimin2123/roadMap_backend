package com.shingu.roadmap.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "로그인 정보 요청 DTO")
public record LoginRequest(
        @Schema(description = "이메일", example = "test@example.com")
        @NotBlank(message = "이메일은 필수입니다.")
        @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "유효한 이메일 형식이 아닙니다.")
        String email,

        @Schema(description = "비밀번호", example = "test123")
        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 8, max = 16, message = "비밀번호는 8~16자여야 합니다.")
        String password
) {
    /** 요청 본문이 DEBUG 로그에 그대로 남으므로 비밀번호를 가린다. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", password=***]";
    }
}
