package com.shingu.roadmap.diagnosis.service;

import com.shingu.roadmap.diagnosis.domain.DiagnosisStatus;
import com.shingu.roadmap.diagnosis.repository.DiagnosisResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 서버 시작 시, 이전 실행에서 중단된 진단을 실패 처리합니다.
 *
 * <p>진단은 메모리에서만 실행되므로 재시작하면 이어갈 수 없고, 기록이 남아 있으면 회원이 새 진단을 시작하지 못합니다.
 * 새 요청을 받기 전에 끝나야 하므로 ApplicationRunner 대신 SmartInitializingSingleton 을 사용합니다.
 * 서버를 여러 대로 늘리면 다른 서버의 진단까지 실패 처리하므로 방식을 바꿔야 합니다.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class InterruptedDiagnosisCleaner implements SmartInitializingSingleton {

    private final DiagnosisResultRepository diagnosisResultRepository;

    @Override
    public void afterSingletonsInstantiated() {
        int count = diagnosisResultRepository.failInterrupted(
                DiagnosisStatus.FAILED, List.of(DiagnosisStatus.PENDING, DiagnosisStatus.IN_PROGRESS));
        if (count > 0) {
            log.warn("중단된 진단 {}건을 실패 처리했습니다.", count);
        }
    }
}
