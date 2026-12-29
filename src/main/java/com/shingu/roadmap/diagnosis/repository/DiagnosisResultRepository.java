package com.shingu.roadmap.diagnosis.repository;

import com.shingu.roadmap.diagnosis.domain.DiagnosisResult;
import com.shingu.roadmap.diagnosis.domain.DiagnosisStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 진단 결과 리포지토리
 */
@Repository
public interface DiagnosisResultRepository extends JpaRepository<DiagnosisResult, Long> {

    /**
     * 회원 ID로 가장 최근 진단 결과 조회
     *
     * @param memberId 회원 ID
     * @return 가장 최근 진단 결과
     */
    Optional<DiagnosisResult> findFirstByMemberIdOrderByCreatedAtDesc(Long memberId);

    /**
     * 회원 ID로 모든 진단 결과 조회 (최신순)
     *
     * @param memberId 회원 ID
     * @return 진단 결과 목록
     */
    List<DiagnosisResult> findByMemberIdOrderByCreatedAtDesc(Long memberId);

    /**
     * 회원 ID와 상태로 진단 결과 조회
     *
     * @param memberId 회원 ID
     * @param status 진단 상태
     * @return 진단 결과 목록
     */
    List<DiagnosisResult> findByMemberIdAndStatus(Long memberId, DiagnosisStatus status);

    /**
     * 회원 ID와 상태로 진행 중인 진단 조회 (단일 결과)
     *
     * @param memberId 회원 ID
     * @param status 진단 상태
     * @return 진행 중인 진단 (없으면 Optional.empty())
     */
    Optional<DiagnosisResult> findFirstByMemberIdAndStatus(Long memberId, DiagnosisStatus status);

    /**
     * 회원 ID와 상태로 가장 최근 진단 조회
     */
    Optional<DiagnosisResult> findFirstByMemberIdAndStatusOrderByCreatedAtDesc(Long memberId, DiagnosisStatus status);

    /**
     * 특정 회원의 완료된 진단 결과 개수 조회
     *
     * @param memberId 회원 ID
     * @param status 진단 상태
     * @return 진단 결과 개수
     */
    long countByMemberIdAndStatus(Long memberId, DiagnosisStatus status);

    /**
     * 회원 ID와 상태로 진행 중인 진단을 비관적 락으로 조회
     *
     * TOCTOU 경쟁 조건을 방지하기 위해 데이터베이스 레벨 락을 사용합니다.
     * 동시에 여러 요청이 들어와도 한 번에 하나의 트랜잭션만 진행 중인 진단을 조회할 수 있습니다.
     *
     * @param memberId 회원 ID
     * @param statusList 확인할 상태 목록 (IN_PROGRESS, PENDING)
     * @return 진행 중인 진단 (없으면 Optional.empty())
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DiagnosisResult d WHERE d.memberId = :memberId AND d.status IN :statusList ORDER BY d.createdAt DESC")
    Optional<DiagnosisResult> findInProgressDiagnosisWithLock(
            @Param("memberId") Long memberId,
            @Param("statusList") List<DiagnosisStatus> statusList
    );

    /**
     * 서버가 진단 도중 종료되어 진행 중으로 남은 기록을 실패로 정리합니다.
     */
    @Modifying
    @Transactional
    @Query("UPDATE DiagnosisResult d SET d.status = :failed WHERE d.status IN :interrupted")
    int failInterrupted(@Param("failed") DiagnosisStatus failed,
                        @Param("interrupted") List<DiagnosisStatus> interrupted);

    /**
     * 회원의 모든 진단 결과 삭제 (회원 탈퇴용)
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM DiagnosisResult d WHERE d.memberId = :memberId")
    void deleteByMemberId(@Param("memberId") Long memberId);
}
