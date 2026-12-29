package com.shingu.roadmap.diagnosis.service;

import com.shingu.roadmap.diagnosis.domain.DiagnosisResult;
import com.shingu.roadmap.diagnosis.domain.DiagnosisResultData;
import com.shingu.roadmap.diagnosis.domain.DiagnosisStatus;
import com.shingu.roadmap.diagnosis.repository.DiagnosisResultRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LatestDiagnosisResultTest {

    private final DiagnosisResultRepository repository = mock(DiagnosisResultRepository.class);
    private final DiagnosisService diagnosisService =
            new DiagnosisService(repository, null, null, null, null, null, null, null);

    @Test
    @DisplayName("가장 최근에 완료된 진단 결과를 돌려준다")
    void returnsLatestCompletedResult() {
        DiagnosisResult diagnosis = mock(DiagnosisResult.class);
        DiagnosisResultData data = mock(DiagnosisResultData.class);
        when(diagnosis.getId()).thenReturn(7L);
        when(diagnosis.getMemberId()).thenReturn(1L);
        when(diagnosis.isCompleted()).thenReturn(true);
        when(diagnosis.getResultData()).thenReturn(data);
        when(data.getSummary()).thenReturn("요약");
        when(repository.findFirstByMemberIdAndStatusOrderByCreatedAtDesc(1L, DiagnosisStatus.COMPLETED))
                .thenReturn(Optional.of(diagnosis));
        when(repository.findById(7L)).thenReturn(Optional.of(diagnosis));

        assertThat(diagnosisService.findLatestDiagnosisResult(1L))
                .hasValueSatisfying(result -> {
                    assertThat(result.diagnosisId()).isEqualTo(7L);
                    assertThat(result.summary()).isEqualTo("요약");
                });
    }

    @Test
    @DisplayName("완료된 진단이 없으면 비어 있다")
    void emptyWithoutCompletedDiagnosis() {
        when(repository.findFirstByMemberIdAndStatusOrderByCreatedAtDesc(1L, DiagnosisStatus.COMPLETED))
                .thenReturn(Optional.empty());

        assertThat(diagnosisService.findLatestDiagnosisResult(1L)).isEmpty();
    }
}
