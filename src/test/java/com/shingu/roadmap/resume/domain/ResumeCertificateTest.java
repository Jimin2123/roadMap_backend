package com.shingu.roadmap.resume.domain;

import com.shingu.roadmap.common.domain.Certificate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResumeCertificateTest {

    @Test
    @DisplayName("아직 저장되지 않은 이력서에도 서로 다른 자격증을 모두 담는다")
    void keepsEveryDistinctCertificate() {
        Resume resume = Resume.builder().build();

        resume.addCertificate(ResumeCertificate.of(resume, Certificate.builder().jmcd("1320").build(), "2023"));
        resume.addCertificate(ResumeCertificate.of(resume, Certificate.builder().jmcd("2290").build(), "2024"));

        assertThat(resume.getCertificates()).hasSize(2);
    }
}
