package com.shingu.roadmap.member.controller;

import com.shingu.roadmap.member.dto.request.MemberRequest;
import com.shingu.roadmap.member.dto.request.ProfileRequest;
import com.shingu.roadmap.member.dto.response.MemberResponse;
import com.shingu.roadmap.member.dto.response.ProfileResponse;
import com.shingu.roadmap.security.model.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Member API", description = "회원 관련 API")
public interface MemberControllerSwagger {

  @Operation(
          summary = "회원 가입",
          description = "회원 정보를 입력하여 회원 가입을 진행합니다.",
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "회원 가입 성공",
                          content = @Content(schema = @Schema(implementation = MemberResponse.class))
                  ),
          }
  )
  ResponseEntity<MemberResponse> signUp(MemberRequest memberRequest);

  @SecurityRequirement(name = "bearerAuth")
  @Operation(
          summary = "사용자 정보 조회",
          description = "사용자 정보를 조회합니다.",
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "사용자 정보 조회 성공",
                          content = @Content(schema = @Schema(implementation = MemberResponse.class))
                  ),
          }
  )
  ResponseEntity<MemberResponse> getMember(CustomUserDetails userDetails);

  @SecurityRequirement(name = "bearerAuth")
  @Operation(
          summary = "사용자 프로필 정보 조회",
          description = "사용자 프로필 정보를 조회합니다.",
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "사용자 프로필 정보 조회 성공",
                          content = @Content(schema = @Schema(implementation = ProfileResponse.class))
                  ),
          }
  )
  ResponseEntity<ProfileResponse> getProfile(CustomUserDetails userDetails);

  @SecurityRequirement(name = "bearerAuth")
  @Operation(
          summary = "프로필 정보 업데이트",
          description = "프로필 정보만 업데이트합니다. (이력서 제외, 기존 이력서는 유지됩니다)",
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "프로필 업데이트 성공",
                          content = @Content(schema = @Schema(implementation = ProfileResponse.class))
                  ),
                  @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없음")
          }
  )
  ResponseEntity<ProfileResponse> updateProfile(
          CustomUserDetails userDetails,
          com.shingu.roadmap.member.dto.request.ProfileUpdateRequest request
  );

  @SecurityRequirement(name = "bearerAuth")
  @Operation(
          summary = "비밀번호 변경",
          description = "현재 비밀번호를 확인한 뒤 변경합니다. 기존 로그인은 해제되어 다시 로그인해야 합니다.",
          responses = {
                  @ApiResponse(responseCode = "204", description = "변경 성공"),
                  @ApiResponse(responseCode = "400", description = "현재 비밀번호 불일치 또는 형식 오류")
          }
  )
  ResponseEntity<Void> changePassword(
          CustomUserDetails userDetails,
          com.shingu.roadmap.member.dto.request.PasswordChangeRequest request
  );

  @SecurityRequirement(name = "bearerAuth")
  @Operation(
          summary = "회원 탈퇴",
          description = "비밀번호를 확인한 뒤 회원과 모든 관련 데이터를 삭제합니다. 복구할 수 없습니다.",
          responses = {
                  @ApiResponse(responseCode = "204", description = "탈퇴 성공"),
                  @ApiResponse(responseCode = "400", description = "비밀번호 불일치")
          }
  )
  ResponseEntity<Void> withdraw(
          CustomUserDetails userDetails,
          com.shingu.roadmap.member.dto.request.WithdrawalRequest request
  );
}
