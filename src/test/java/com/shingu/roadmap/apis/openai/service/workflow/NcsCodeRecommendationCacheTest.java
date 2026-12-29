package com.shingu.roadmap.apis.openai.service.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shingu.roadmap.apis.ncs.service.NcsApiService;
import com.shingu.roadmap.apis.openai.client.OpenAiClient;
import com.shingu.roadmap.apis.openai.util.JsonResponseParser;
import com.shingu.roadmap.apis.openai.util.ResumeTextFormatter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig
class NcsCodeRecommendationCacheTest {

    @Configuration
    @EnableCaching
    @Import({NcsCodeRecommendationWorkflow.class, JsonResponseParser.class, ObjectMapper.class})
    static class Config {
        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager();
        }

        @Bean
        KeyGenerator openAiCacheKeyGenerator() {
            return (target, method, params) -> params[0];
        }
    }

    @Autowired NcsCodeRecommendationWorkflow workflow;
    @MockitoBean OpenAiClient openAiClient;
    @MockitoBean NcsApiService ncsApiService;
    @MockitoBean ResumeTextFormatter resumeTextFormatter;

    @Test
    @DisplayName("빈 결과는 캐시하지 않고, 찾은 결과만 캐시한다")
    void cachesOnlyFoundCodes() {
        when(openAiClient.generateNcsCodeResponse(anyString()))
                .thenReturn(Mono.just("[]"), Mono.just("[\"14010201\"]"));

        assertThat(workflow.recommendDesiredJobCodeUsingAssistant("건축시공").block()).isEmpty();
        assertThat(workflow.recommendDesiredJobCodeUsingAssistant("건축시공").block()).containsExactly("14010201");
        assertThat(workflow.recommendDesiredJobCodeUsingAssistant("건축시공").block()).containsExactly("14010201");

        verify(openAiClient, times(2)).generateNcsCodeResponse(anyString());
    }
}
