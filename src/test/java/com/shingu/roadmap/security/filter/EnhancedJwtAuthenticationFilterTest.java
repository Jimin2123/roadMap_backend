package com.shingu.roadmap.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shingu.roadmap.security.event.SecurityEventPublisher;
import com.shingu.roadmap.security.jwt.JwtUtil;
import com.shingu.roadmap.security.jwt.TokenType;
import com.shingu.roadmap.security.jwt.TokenValidationResult;
import com.shingu.roadmap.security.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EnhancedJwtAuthenticationFilterTest {

    private final JwtUtil jwtUtil = mock(JwtUtil.class);
    private final EnhancedJwtAuthenticationFilter filter = new EnhancedJwtAuthenticationFilter(
            jwtUtil, mock(CustomUserDetailsService.class), mock(SecurityEventPublisher.class),
            new ObjectMapper().findAndRegisterModules());

    @Test
    @DisplayName("컨트롤러 예외를 401 로 바꾸지 않고 그대로 전파한다")
    void propagatesDownstreamException() {
        FilterChain chain = (request, response) -> {
            throw new IllegalStateException("controller bug");
        };
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThatThrownBy(() -> filter.doFilter(new MockHttpServletRequest(), response, chain))
                .isInstanceOf(IllegalStateException.class);
        assertThat(response.getStatus()).isNotEqualTo(401);
    }

    @Test
    @DisplayName("위조된 토큰은 401 로 막고 다음 단계로 넘기지 않는다")
    void rejectsInvalidToken() throws Exception {
        when(jwtUtil.validateToken("bad-token", TokenType.ACCESS)).thenReturn(TokenValidationResult.signatureInvalid());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer bad-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        verifyNoInteractions(chain);
    }
}
