package br.com.wagnersoft.patagonia.integration;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import br.com.wagnersoft.patagonia.config.AppProperties;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Realiza as consultas na API Babilonia.
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Component
public class BabiloniaClient {

  private static final Logger LOGGER = LoggerFactory.getLogger(BabiloniaClient.class);

  private final AppProperties properties;

  private final HttpClient httpClient; // Bean criado pelo HttpClientConfig da package config

  public BabiloniaClient(HttpClient httpClient, AppProperties properties) {
    this.httpClient = httpClient;
    this.properties = properties;
  }

  public Map<Integer, String> obterLocalidades() {
    try {
      HttpResponse<String> response = this.makeRequest("/v1/localidade");
      ObjectMapper objectMapper = new ObjectMapper();
      return objectMapper.readValue(response.body(), new TypeReference<Map<Integer, String>>() { });
    } catch (Exception e) {
      return Collections.emptyMap();
    }
  }

  private HttpResponse<String> makeRequest(String x) throws InterruptedException, IOException {

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(properties.getBabilonia().getUrl() + x))
        .header("Accept", "application/json")
        .header("x-api-key", properties.getBabilonia().getXApiKey())
        .timeout(Duration.ofSeconds(10))
        .GET()
        .build();

    HttpResponse<String> response;
    try {

      response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() != 200) {
        LOGGER.error("Erro da API Babilonia. HTTP " + response.statusCode());
      }

      return response;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      LOGGER.error("Thread interrompida ao acessar Babilonia", e);
      throw e;
    } catch (IOException e) {
      LOGGER.error("Erro ao acessar Babilonia", e);
      throw e;
    }
  }

}
