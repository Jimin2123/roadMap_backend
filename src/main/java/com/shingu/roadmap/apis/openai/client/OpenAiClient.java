package com.shingu.roadmap.apis.openai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.shingu.roadmap.apis.openai.config.OpenAiConfig;
import com.shingu.roadmap.apis.openai.error.OpenAiErrorHandler;
import com.shingu.roadmap.apis.openai.logging.SecureLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class OpenAiClient {

  private static final String NCS_CODE_INSTRUCTIONS = """
          NCS 직무 코드는 반드시 파일 검색으로 찾은 내용에 있는 8자리 코드만 사용하세요.
          파일에서 확인하지 못한 코드는 추측해서 만들지 마세요.
          요청에 적힌 출력 형식만 지키고, 출처 표시나 설명은 붙이지 마세요.
          """;

  private final OpenAiConfig config;
  private final OpenAiErrorHandler errorHandler;
  private final SecureLogger secureLogger;

  @Qualifier("openAiWebClient")
  private final WebClient openAiWebClient;

  /**
   * OpenAI Chat Completion API 호출
   * @param messages system/user/assistant 역할의 message 목록
   * @return OpenAI가 생성한 응답 메시지 텍스트
   */
  public Mono<String> generateChatCompletion(List<Map<String, String>> messages) {
    String sessionKey = generateSessionKey();
    String operation = "generateChatCompletion";

    secureLogger.logApiCall(sessionKey, "/chat/completions",
        messages.toString().length());

    Map<String, Object> requestBody = Map.of(
            "model", config.getModel(),
            "temperature", config.getTemperature(),
            "messages", messages
    );

    long startTime = System.currentTimeMillis();

    return openAiWebClient.post()
            .uri("/chat/completions")
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(JsonNode.class)
            .map(json -> {
              String response = json.path("choices").get(0).path("message").path("content").asText();
              long duration = System.currentTimeMillis() - startTime;
              secureLogger.logApiResponse(sessionKey, response.length(), duration);
              return response;
            })
            .onErrorMap(throwable -> {
              OpenAiErrorHandler.OpenAiException exception = errorHandler.createException(
                  sessionKey, operation, throwable);
              errorHandler.handleCriticalError(errorHandler.createErrorContext(
                  sessionKey, operation, throwable));
              return exception;
            });
  }

  /**
   * OpenAI 벡터 저장소에 올려 둔 NCS 코드 파일을 검색해 답변을 생성합니다. (Responses API)
   * @param userInput 사용자 입력
   * @return 모델이 생성한 응답 텍스트
   */
  public Mono<String> generateNcsCodeResponse(String userInput) {
    String sessionKey = generateSessionKey();
    String operation = "generateNcsCodeResponse";
    String vectorStoreId = config.getNcsCodeVectorStoreId();

    if (vectorStoreId == null || vectorStoreId.isBlank()) {
      return Mono.error(errorHandler.createException(sessionKey, operation,
              new IllegalStateException("NCS_CODE_VECTOR_STORE_ID 환경 변수가 비어 있습니다.")));
    }

    secureLogger.logApiCall(sessionKey, "/responses", userInput.length());

    Map<String, Object> requestBody = Map.of(
            "model", config.getModel(),
            "temperature", config.getTemperature(),
            "instructions", NCS_CODE_INSTRUCTIONS,
            "input", userInput,
            "tools", List.of(Map.of(
                    "type", "file_search",
                    "vector_store_ids", List.of(vectorStoreId))),
            "tool_choice", "required",
            "store", false // 이력서 내용이 들어가므로 OpenAI 에 응답을 보관하지 않는다
    );

    long startTime = System.currentTimeMillis();

    return openAiWebClient.post()
            .uri("/responses")
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(JsonNode.class)
            .map(this::extractOutputText)
            .timeout(Duration.ofSeconds(60))
            .doOnNext(response -> secureLogger.logApiResponse(
                    sessionKey, response.length(), System.currentTimeMillis() - startTime))
            .onErrorMap(throwable -> {
              OpenAiErrorHandler.OpenAiException exception = errorHandler.createException(
                  sessionKey, operation, throwable);
              errorHandler.handleCriticalError(errorHandler.createErrorContext(
                  sessionKey, operation, throwable));
              return exception;
            });
  }

  // output 배열에는 file_search_call 항목도 섞여 있어 message 의 output_text 만 모은다
  private String extractOutputText(JsonNode json) {
    StringBuilder text = new StringBuilder();
    for (JsonNode item : json.path("output")) {
      for (JsonNode content : item.path("content")) {
        if ("output_text".equals(content.path("type").asText())) {
          text.append(content.path("text").asText());
        }
      }
    }
    if (text.isEmpty()) {
      throw new RuntimeException("OpenAI 응답에 텍스트가 없습니다. status: " + json.path("status").asText());
    }
    return text.toString();
  }

  private String generateSessionKey() {
    return "session_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
  }
}