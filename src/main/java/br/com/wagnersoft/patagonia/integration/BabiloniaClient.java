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
import br.com.wagnersoft.patagonia.exceptions.BabiloniaException;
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

  /** Bean criado em HttpClientConfig.*/
  private final HttpClient httpClient;

  public BabiloniaClient(HttpClient httpClient, AppProperties properties) {
    this.httpClient = httpClient;
    this.properties = properties;
  }

  public Map<Integer, String> obterLocalidades() {
    try {
      HttpResponse<String> response = this.makeRequest("/v1/localidade");
      ObjectMapper objectMapper = new ObjectMapper();
      LOGGER.debug("{}", response);
      return objectMapper.readValue(response.body(), new TypeReference<Map<Integer, String>>() { });
    } catch (Exception e) {
      return Collections.emptyMap();
    }
  }

  private HttpResponse<String> makeRequest(String apiUrl) {

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(properties.getBabilonia().getUrl() + apiUrl))
        .header("Accept", "application/json")
        .header("x-api-key", properties.getBabilonia().getXApiKey())
        .timeout(Duration.ofSeconds(10))
        .GET()
        .build();

    HttpResponse<String> response;
    try {

      response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() != 200) {
        throw new BabiloniaException("HTTP " + response.statusCode());
      }

      return response;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new BabiloniaException("Thread interrompida ao acessar Babilonia", e);
    } catch (IOException e) {
      throw new BabiloniaException("Erro acessando a API", e);
    }
  }

}
