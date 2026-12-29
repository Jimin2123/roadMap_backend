package com.shingu.roadmap.apis.openai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shingu.roadmap.apis.openai.config.OpenAiClientConfig;
import com.shingu.roadmap.apis.openai.config.OpenAiConfig;
import com.shingu.roadmap.apis.openai.error.OpenAiErrorHandler;
import com.shingu.roadmap.apis.openai.logging.SecureLogger;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenAiClientTest {

    private final OpenAiConfig config = new OpenAiConfig();
    private HttpServer server;
    private volatile String requestPath;
    private volatile String requestBody;
    private volatile String responseBody;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            requestPath = exchange.getRequestURI().getPath();
            requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] body = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();

        config.setApiKey("test");
        config.setBaseUrl("http://127.0.0.1:" + server.getAddress().getPort());
        config.setModel("gpt-4o");
        config.setTemperature(0.7);
        config.setNcsCodeVectorStoreId("vs_test");
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    private OpenAiClient client() {
        SecureLogger logger = new SecureLogger();
        return new OpenAiClient(config, new OpenAiErrorHandler(logger), logger,
                new OpenAiClientConfig().openAiWebClient(config));
    }

    @Test
    @DisplayName("벡터 저장소를 검색하도록 요청하고 답변 텍스트만 돌려준다")
    void searchesVectorStore() throws Exception {
        responseBody = """
                {"status":"completed","output":[
                  {"type":"file_search_call","status":"completed","queries":["건축시공"]},
                  {"type":"message","role":"assistant","content":[
                    {"type":"output_text","text":"[\\"14030101\\"]","annotations":[]}]}]}
                """;

        assertThat(client().generateNcsCodeResponse("추천해줘").block()).isEqualTo("[\"14030101\"]");

        JsonNode sent = new ObjectMapper().readTree(requestBody);
        assertThat(requestPath).isEqualTo("/v1/responses");
        assertThat(sent.at("/tools/0/type").asText()).isEqualTo("file_search");
        assertThat(sent.at("/tools/0/vector_store_ids/0").asText()).isEqualTo("vs_test");
        assertThat(sent.path("store").asBoolean(true)).isFalse();
    }

    @Test
    @DisplayName("답변 텍스트가 없으면 실패한다")
    void failsWithoutText() {
        responseBody = "{\"status\":\"incomplete\",\"output\":[]}";

        assertThatThrownBy(() -> client().generateNcsCodeResponse("추천해줘").block())
                .hasMessageContaining("incomplete");
    }

    @Test
    @DisplayName("벡터 저장소 ID 가 없으면 요청을 보내지 않고 설정 이름을 알려준다")
    void failsWithoutVectorStoreId() {
        config.setNcsCodeVectorStoreId("");

        assertThatThrownBy(() -> client().generateNcsCodeResponse("추천해줘").block())
                .hasMessageContaining("NCS_CODE_VECTOR_STORE_ID");
        assertThat(requestPath).isNull();
    }
}
