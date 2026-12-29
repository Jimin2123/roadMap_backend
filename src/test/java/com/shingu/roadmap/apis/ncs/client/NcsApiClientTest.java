package com.shingu.roadmap.apis.ncs.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shingu.roadmap.apis.ncs.config.NcsApiProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class NcsApiClientTest {

    private MockRestServiceServer server;
    private NcsApiClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        NcsApiProperties properties = new NcsApiProperties();
        properties.setBaseUrl("https://ncs.test/ncsInfo");
        properties.setServiceKey("key");
        ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json().build();
        client = new NcsApiClient(builder.build(), properties, objectMapper);
    }

    private void respond(String path, String body) {
        server.expect(requestTo(startsWith("https://ncs.test/ncsInfo/" + path + "?")))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "[{\"dutyCd\":\"14010201\"}]",
            "{\"row\":[{\"dutyCd\":\"14010201\"}]}",
            "{\"row\":{\"dutyCd\":\"14010201\"}}"
    })
    @DisplayName("목록이 배열이든 row 로 감싸져 있든 읽는다")
    void readsEveryListShape(String data) {
        respond("ncsDutyInfo", "{\"data\":" + data + ",\"dataInfo\":{\"code\":\"200\"}}");

        assertThat(client.getOccupation("14010201").data()).singleElement()
                .extracting("dutyCd").isEqualTo("14010201");
    }

    @Test
    @DisplayName("인증키 오류는 안내 문구와 함께 실패한다")
    void reportsKeyError() {
        respond("ncsDutyInfo", """
                {"OpenAPI_ServiceResponse":{"cmmMsgHeader":{"returnAuthMsg":"등록되지 않은 서비스키"}}}""");

        assertThatThrownBy(() -> client.getOccupation("14010201")).hasMessageContaining("등록되지 않은 서비스키");
    }
}
