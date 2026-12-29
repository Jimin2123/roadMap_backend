package com.shingu.roadmap.apis.openai.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Validated
@Configuration
@ConfigurationProperties(prefix = "openai")
@Data
public class OpenAiConfig {

  @NotBlank
  private String apiKey;

  @NotBlank
  private String baseUrl;

  @NotBlank
  private String model;

  // 비어 있어도 서버는 켜지고, NCS 코드 추천을 호출할 때만 실패한다
  private String ncsCodeVectorStoreId;

  @Min(0) @Max(1)
  private double temperature;
}
