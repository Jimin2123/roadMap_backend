package com.shingu.roadmap.apis.openai.service.workflow;

import com.shingu.roadmap.apis.ncs.domain.NcsOccupation;
import com.shingu.roadmap.apis.ncs.service.NcsApiService;
import com.shingu.roadmap.apis.saramin.client.SaraminClient;
import com.shingu.roadmap.apis.saramin.dto.response.SaraminJobListResponse;
import com.shingu.roadmap.member.domain.Profile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobRecommendationWorkflowTest {

    private final SaraminClient saraminClient = mock(SaraminClient.class);
    private final NcsApiService ncsApiService = mock(NcsApiService.class);
    private final JobRecommendationWorkflow workflow =
            new JobRecommendationWorkflow(saraminClient, null, null, ncsApiService, null, null);

    @Test
    @DisplayName("최신 공고를 빠뜨리지 않도록 0페이지부터 마지막 페이지까지 조회한다")
    void readsEveryPageFromZero() {
        when(ncsApiService.filterValidNcsCodes(Set.of("20010202"))).thenReturn(Set.of(mock(NcsOccupation.class)));
        // 경력 조건에 맞지 않는 공고만 있어 AI 를 부르지 않고 끝까지 넘어간다. 21건이면 0, 1 두 페이지다.
        SaraminJobListResponse.Jobs.Job unsuitable = mock(SaraminJobListResponse.Jobs.Job.class, RETURNS_DEEP_STUBS);
        when(unsuitable.position().experienceLevel().name()).thenReturn("경력 30년↑");
        when(saraminClient.getJobList(any(), anyInt(), any(), any(), any(), any()))
                .thenReturn(new SaraminJobListResponse(
                        new SaraminJobListResponse.Jobs(1, 0, "21", List.of(unsuitable))));

        Profile profile = mock(Profile.class, RETURNS_DEEP_STUBS);
        when(profile.getDesiredJobs()).thenReturn(Set.of());
        when(profile.getResume()).thenReturn(null);

        workflow.recommendJobs(profile, "20010202", null).block();

        InOrder order = inOrder(saraminClient);
        order.verify(saraminClient).getJobList(any(), eq(0), any(), any(), any(), any());
        order.verify(saraminClient).getJobList(any(), eq(1), any(), any(), any(), any());
        order.verifyNoMoreInteractions();
    }
}
