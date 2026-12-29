package com.shingu.roadmap.apis.youthPolicy.client;

import com.shingu.roadmap.apis.youthPolicy.config.YouthPolicyProperties;
import com.shingu.roadmap.apis.youthPolicy.dto.response.YouthPolicyListResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
public class YouthPolicyClient {
  private final YouthPolicyProperties youthPolicyProperties;
  private final RestClient restClient;

  YouthPolicyClient(@Qualifier("youthPolicyRestClient") RestClient restClient,
                    YouthPolicyProperties properties) {
    this.youthPolicyProperties = properties;
    this.restClient = restClient;
  }

  public YouthPolicyListResponse getYouthPolicyList(int pageNum, int pageSize, String sigunguCode) {
    UriComponentsBuilder builder = UriComponentsBuilder
            .fromUriString(youthPolicyProperties.getBaseUrl())
            .queryParam("apiKeyNm", youthPolicyProperties.getApiKey())
            .queryParam("pageNum", pageNum)
            .queryParam("pageSize", pageSize)
            .queryParam("pageType", "1")
            .queryParam("rtnType", "JSON");
    // 이름은 zipCd 지만 우편번호가 아니라 시군구 코드를 받는다.
    if (sigunguCode != null) {
      builder.queryParam("zipCd", sigunguCode);
    }

    String uri = builder.build(false).encode().toUriString();

    return restClient.get()
            .uri(uri)
            .retrieve()
            .body(YouthPolicyListResponse.class);
  }
}
