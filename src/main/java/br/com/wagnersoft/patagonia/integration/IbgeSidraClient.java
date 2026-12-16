package br.com.wagnersoft.patagonia.integration;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import br.com.wagnersoft.patagonia.config.AppProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Reaqliza as consultas na API SIDRA do IBGE.
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Component
public class IbgeSidraClient {

  private static final Logger LOGGER = LoggerFactory.getLogger(IbgeSidraClient.class);

  private final AppProperties properties;

  private final HttpClient httpClient; // Bean criado pelo HttpClientConfig da package config

  public IbgeSidraClient(HttpClient httpClient, AppProperties properties) {
    this.httpClient = httpClient;
    this.properties = properties;
  }

  public Double obterPib(Long munId) {
    
    HttpResponse<String> response = this.makeRequest("/values/t/5938/n6/" + munId + "/v/37");

    ObjectMapper objectMapper = new ObjectMapper();
    JsonNode root = objectMapper.readTree(response.body());

    // O array de resposta tem sempre dois elemtentos (cabeçalho e os itens)
    if (root.size() < 2) {
      throw new RuntimeException("Nenhum dado encontrado: COD " + munId);
    }

    // PIB retornado está no atributo "V" de valor em milhões de Reais
    Double pib = root.get(1).get("V").asDouble();
    
    LOGGER.info("PIB carregado (COD {}): {}", munId, pib);
    return pib;
  }

  public Long obterPopulacao(Long munId) {
    
    HttpResponse<String> response = this.makeRequest("/values/t/6579/n6/" + munId + "/v/9324");

    ObjectMapper objectMapper = new ObjectMapper();
    JsonNode root = objectMapper.readTree(response.body());

    // O array de resposta tem sempre dois elemtentos (cabeçalho e os itens)
    if (root.size() < 2) {
      throw new RuntimeException("Nenhum dado encontrado: COD " + munId);
    }

    // População retornada está no atributo "V" de valor
    Long pop = root.get(1).get("V").asLong();
    
    LOGGER.info("Pop carregada (COD {}): {}", munId, pop);
    return pop;
  }
  
  private HttpResponse<String> makeRequest(String x) {

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(properties.getIbgeSidra().getUrl() + x))
        .header("Accept", "application/json")
        .timeout(Duration.ofSeconds(10))
        .GET()
        .build();

    HttpResponse<String> response;
    try {

      response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() != 200) {
        throw new RuntimeException("Erro da API IBGE SIDRA. HTTP " + response.statusCode());
      }

      return response;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Thread interrompida ao acessar IBGE SIDRA", e);
    } catch (IOException e) {
      LOGGER.error("{}", e);
      throw new RuntimeException("Erro ao acessar IBGE SIDRA", e);
    }
  }

}
