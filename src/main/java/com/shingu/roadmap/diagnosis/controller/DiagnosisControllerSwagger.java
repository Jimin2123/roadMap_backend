package com.shingu.roadmap.diagnosis.controller;

import com.shingu.roadmap.diagnosis.dto.request.JobConfirmationRequest;
import com.shingu.roadmap.diagnosis.dto.response.DiagnosisProgressResponse;
import com.shingu.roadmap.diagnosis.dto.response.DiagnosisResultResponse;
import com.shingu.roadmap.security.model.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "Diagnosis API", description = "진단 관련 API")
public interface DiagnosisControllerSwagger {

    @Operation(
            summary = "진단 실행",
            description = "사용자의 데이터를 기반으로 진단을 실행합니다."
    )
    ResponseEntity<DiagnosisProgressResponse> runDiagnosis(
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "진단 과정 실시간 스트리밍 (SSE)",
            description = "진단 과정의 실시간 업데이트를 스트리밍 방식으로 제공합니다."
    )
    SseEmitter streamDiagnosisProgress(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "진단 ID") @PathVariable("id") Long diagnosisId
    );

    @Operation(
            summary = "최근 진단 결과 조회",
            description = "가장 최근에 완료한 진단 결과를 조회합니다. 완료한 진단이 없으면 204를 반환합니다."
    )
    ResponseEntity<DiagnosisResultResponse> getLatestDiagnosisResult(
            @AuthenticationPrincipal CustomUserDetails userDetails
    );

    @Operation(
            summary = "최종 진단 결과 조회",
            description = "진단이 완료된 후 최종 결과를 조회합니다."
    )
    ResponseEntity<DiagnosisResultResponse> getFinalDiagnosisResult(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "진단 ID") @PathVariable("id") Long diagnosisId
    );

    @Operation(
            summary = "(Human-in-the-loop) 사용자가 직접 직무 선택",
            description = "AI의 신뢰도가 낮을 경우 사용자가 직접 직무를 선택하여 진단을 재개합니다. 비동기로 실행되며 SSE로 진행 상황을 확인할 수 있습니다."
    )
    ResponseEntity<DiagnosisProgressResponse> selectJobManually(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "진단 ID") @PathVariable("id") Long diagnosisId,
            @RequestBody JobConfirmationRequest request
    );
}
