package com.shingu.roadmap.apis.ncs.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shingu.roadmap.apis.ncs.config.NcsApiProperties;
import com.shingu.roadmap.apis.ncs.dto.response.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
public class NcsApiClient {

  private final NcsApiProperties ncsApiProperties;
  private final RestClient restClient;
  private final ObjectMapper objectMapper;

  NcsApiClient(@Qualifier("ncsRestClient") RestClient restClient, NcsApiProperties ncsApiProperties,
               ObjectMapper objectMapper) {
    this.restClient = restClient;
    this.ncsApiProperties = ncsApiProperties;
    this.objectMapper = objectMapper;
  }

  /**
   * NCS 직무정보 API
   * @apiNote NCS직무코드로 요청하면 직무명, 직무정의 등 NCS 직무에 대한 정보를 조회 할 수 있다.
   * @param ncsCode NCS 코드
   * @return NCS 직무정보 응답 DTO
   */
  public NcsOccupationResponse getOccupation(String ncsCode) {
    UriComponentsBuilder builder = UriComponentsBuilder
            .fromUriString(ncsApiProperties.getBaseUrl() + "/ncsDutyInfo")
            .queryParam("serviceKey", ncsApiProperties.getServiceKey().trim())
            .queryParam("pageNo", 1)
            .queryParam("numOfRows", 10)
            .queryParam("returnType", "JSON")
            .queryParam("dutyCd", ncsCode);

    URI uri = builder.build(true).encode().toUri();

    return fetch(uri, NcsOccupationResponse.class);
  }

  /**
   * NCS 훈련기준 고려사항 API
   * @apiNote NCS직무코드로 요청하면 훈련기준 고려사항(관련자격종목, 작업활동영역,
   * NCS 관련 직종, 관련 홈페이지 안내) 정보를 조회 할 수 있다.
   * @param ncsCode NCS 코드
   * @return NcsTrainingStandardResponse - NCS 훈련기준 응답 DTO
   */
  public NcsTrainingStandardResponse getNcsTrainingStandard(String ncsCode) {
    UriComponentsBuilder builder = UriComponentsBuilder
            .fromUriString(ncsApiProperties.getBaseUrl() + "/ncsTrainCsdrInfo")
            .queryParam("serviceKey", ncsApiProperties.getServiceKey().trim())
            .queryParam("returnType", "JSON")
            .queryParam("dutyCd", ncsCode);

    URI uri = builder.build(true).encode().toUri();

    return fetch(uri, NcsTrainingStandardResponse.class);
  }

  /**
   * NCS 직책 조회 API
   * @apiNote  NCS직무코드 요청하면 직책(직책 수준, 능력단위) 정보를 조회 할 수 있다.
   * @param ncsCode NCS 코드
   * @return NcsJobPositionResponse - NCS 직책 응답 DTO
   */
  public NcsJobPositionResponse getNcsJobPosition(String ncsCode) {
    UriComponentsBuilder builder = UriComponentsBuilder
            .fromUriString(ncsApiProperties.getBaseUrl() + "/ncsClposInfo")
            .queryParam("serviceKey", ncsApiProperties.getServiceKey().trim())
            .queryParam("returnType", "JSON")
            .queryParam("dutyCd", ncsCode);
    URI uri = builder.build(true).encode().toUri();

    return fetch(uri, NcsJobPositionResponse.class);
  }

  /**
   * NCS 능력단위	API
   * @apiNote NCS직무코드로 요청하면 능력단위 명칭, 분류번호, 능력단위의 정의 등 능력단위에 대한 정보를 조회 할 수 있다.
   * @param ncsCode NCS 코드
   */
  public NcsCompUnitResponse getNcsCompetencyUnit(String ncsCode) {
    UriComponentsBuilder builder = UriComponentsBuilder
            .fromUriString(ncsApiProperties.getBaseUrl() + "/ncsCompeUnitInfo")
            .queryParam("serviceKey", ncsApiProperties.getServiceKey().trim())
            .queryParam("returnType", "JSON")
            .queryParam("pageNo", 1)
            .queryParam("numOfRows", 10)
            .queryParam("dutyCd", ncsCode);

    URI uri = builder.build(true).encode().toUri();

    return fetch(uri, NcsCompUnitResponse.class);
  }

  /**
   * NCS 수행준거 KSA(지식/기술/태도) API
   * @apiNote NCS직무코드와 능력단위코드로 요청하면 수행준거와 KSA(지식/기술/태도) 정보를 조회 할 수 있다.
   * @param ncsCode
   * @param compUnitCd
   */
  public NcsKsaResponse getNcsKsaByDutyCode(String ncsCode, String compUnitCd) {
    UriComponentsBuilder builder = UriComponentsBuilder
            .fromUriString(ncsApiProperties.getBaseUrl() + "/ncsKsaInfo")
            .queryParam("serviceKey", ncsApiProperties.getServiceKey().trim())
            .queryParam("returnType", "JSON")
            .queryParam("pageNo", 1)
            .queryParam("numOfRows", 10)
            .queryParam("dutyCd", ncsCode)
            .queryParam("compUnitCd", compUnitCd);

    URI uri = builder.build(true).encode().toUri();

    return fetch(uri, NcsKsaResponse.class);
  }

  private <T> T fetch(URI uri, Class<T> responseType) {
    JsonNode root = restClient.get().uri(uri).retrieve().body(JsonNode.class);
    // 인증키 오류 등은 HTTP 200 이어도 data 대신 안내 문구가 온다
    if (root == null || !root.has("dataInfo")) {
      JsonNode message = root == null ? null : root.findValue("returnAuthMsg");
      throw new IllegalStateException("NCS API 오류: " + (message == null ? "알 수 없는 응답" : message.asText()));
    }
    return objectMapper.convertValue(unwrapRows(root), responseType);
  }

  // 목록이 [..] 대신 {"row": [..]} 나 {"row": {..}} 로 와도 같은 배열로 맞춘다
  private JsonNode unwrapRows(JsonNode node) {
    if (!node.isObject()) return node;
    if (node.size() == 1 && node.has("row")) {
      JsonNode row = node.get("row");
      return row.isArray() ? row : objectMapper.createArrayNode().add(row);
    }
    ObjectNode result = objectMapper.createObjectNode();
    node.fields().forEachRemaining(field -> result.set(field.getKey(), unwrapRows(field.getValue())));
    return result;
  }
}
