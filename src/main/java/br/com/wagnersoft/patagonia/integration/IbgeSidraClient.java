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
import br.com.wagnersoft.patagonia.exceptions.IbgeSidraException;
import tools.jackson.core.JacksonException;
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

  /* Tabelas e variáveis do modelo IBGE */
  private static final String TABELA_PIB = "5938";
  private static final String VARIAVEL_PIB = "37";

  private static final String TABELA_POP = "6579";
  private static final String VARIAVEL_POP = "9324";

  /** Bean criado em HttpClientConfig.*/
  private final HttpClient httpClient;

  private final AppProperties properties;

  private final ObjectMapper objectMapper;

  public IbgeSidraClient(AppProperties properties, HttpClient httpClient, ObjectMapper objectMapper) {
    this.httpClient = httpClient;
    this.properties = properties;
    this.objectMapper = objectMapper;
  }

  public Double obterPib(Long munId) {

    if (munId == null) {
      throw new IllegalArgumentException("Código do município não pode ser nulo");
    }

    JsonNode node = this.obterValor("/values/t/" + TABELA_PIB + "/n6/" + munId + "/v/" + VARIAVEL_PIB);

    Double pib = node.asDouble();

    LOGGER.debug("PIB (COD {}): {}", munId, pib);
    return pib;
  }

  public Long obterPopulacao(Long munId) {

    if (munId == null) {
      throw new IllegalArgumentException("Código do município não pode ser nulo");
    }

    JsonNode node = this.obterValor("/values/t/" + TABELA_POP + "/n6/" + munId + "/v/" + VARIAVEL_POP);

    Long pop = node.asLong();

    LOGGER.debug("POPULAÇÃO (COD {}): {}", munId, pop);
    return pop;
  }

  private JsonNode obterValor(String apiUrl) {

    HttpResponse<String> response = makeRequest(apiUrl);

    try {
      JsonNode root = objectMapper.readTree(response.body());

      // O array de resposta tem sempre dois elementos (cabeçalho e valores)
      if (root.size() < 2) {
        throw new RuntimeException("Nenhum dado encontrado");
      }

      // No segundo elemento está o campo V com o valor
      JsonNode valor = root.get(1).path("V");

      if (valor.isMissingNode() || valor.isNull()) {
        throw new RuntimeException("Campo V não encontrado para o município");
      }

      return valor;

    } catch (JacksonException e) {
      throw new RuntimeException("Erro ao processar JSON", e);
    }
  }

  private HttpResponse<String> makeRequest(String apiUrl) {

    String url = properties.getIbgeSidra().getUrl().replaceAll("/$", "");

    URI uri = URI.create(url + apiUrl);

    HttpRequest request = HttpRequest.newBuilder()
        .uri(uri)
        .header("Accept", "application/json")
        .timeout(Duration.ofSeconds(properties.getIbgeSidra().getTimeout()))
        .GET()
        .build();

    HttpResponse<String> response;
    try {

      response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() > 200) {
        throw new IbgeSidraException( String.format("Erro da API IBGE SIDRA. HTTP %d. URL=%s", response.statusCode(), request.uri()));
      }

      return response;
    } catch (InterruptedException e) {
      LOGGER.error("Thread interrompida ao acessar IBGE SIDRA", e);
      Thread.currentThread().interrupt();
      throw new IbgeSidraException("Thread interrompida ao acessar IBGE SIDRA", e);
    } catch (IOException e) {
      LOGGER.error("Erro ao acessar IBGE SIDRA", e);
      throw new IbgeSidraException("Erro ao acessar IBGE SIDRA", e);
    }
  }

}
