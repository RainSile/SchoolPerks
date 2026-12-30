package com.campus.perks.integration.adapter;

import static org.assertj.core.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class PineconeVectorAdapterTest {
  private final ObjectMapper json = new ObjectMapper();
  private final String missing =
      """
      {"error":{"code":"NOT_FOUND","message":"Namespace not found"},"status":404}
      """;

  @Test
  void deletingFromAnAbsentNamespaceIsIdempotent() throws Exception {
    assertThat(PineconeVectorAdapter.parseResponse(
        json, "delete", 404, missing.getBytes(StandardCharsets.UTF_8)).isEmpty()).isTrue();
  }

  @Test
  void otherErrorsAndNonDeleteRequestsStillFail() {
    reject("search", 404, missing);
    reject("upsert", 404, missing);
    reject("delete", 404, missing.replace("Namespace", "Index"));
    reject("delete", 404, missing.replace("NOT_FOUND", "INVALID_ARGUMENT"));
    reject("delete", 404, "{}");
    reject("delete", 401, missing);
    reject("delete", 503, missing);
  }

  private void reject(String action, int status, String body) {
    assertThatThrownBy(() -> PineconeVectorAdapter.parseResponse(
        json, action, status, body.getBytes(StandardCharsets.UTF_8)))
        .isInstanceOf(IllegalStateException.class);
  }
}
