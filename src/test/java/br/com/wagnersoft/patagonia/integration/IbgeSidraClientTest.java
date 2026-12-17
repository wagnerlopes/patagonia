package br.com.wagnersoft.patagonia.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.wagnersoft.patagonia.config.AppProperties;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class IbgeSidraClientTest {

  @Mock
  private HttpClient httpClient;

  @Mock
  private @Nullable HttpResponse<Object> response;

  private AppProperties properties;

  private IbgeSidraClient client;

  @BeforeEach
  void setup() {

    properties = new AppProperties();

    AppProperties.IbgeSidra ibge = new AppProperties.IbgeSidra();

    ibge.setUrl("https://api.teste");
    ibge.setTimeout(10L);

    properties.setIbgeSidra(ibge);

    client = new IbgeSidraClient(properties, httpClient, new ObjectMapper());

  }

  @Test
  void deveObterPib() throws Exception {
    //Arrange
    when(httpClient.send(any(), any())).thenReturn(response);

    when(response.statusCode()).thenReturn(200);

    when(response.body())
    .thenReturn("""
        [
         {
           "V": "Valor"
         },
         {
           "V": "1.0"
         }
        ]
         """);

    // Act
    Double resultado = client.obterPib(1L);

    // Assert
    assertThat(resultado).isEqualTo(1.0);
  }

  @Test
  void deveRetornarExcecaoQuandoMunIdIsNull() throws Exception {

    // Assert
    assertThrows(IllegalArgumentException.class, () -> client.obterPib(null));
    assertThrows(IllegalArgumentException.class, () -> client.obterPopulacao(null));
    
  }
  
  @Test
  void deveObterPopulacao() throws Exception {
    //Arrange
    when(httpClient.send(any(), any())).thenReturn(response);

    when(response.statusCode()).thenReturn(200);

    when(response.body())
    .thenReturn("""
        [
         {
           "V": "Valor"
         },
         {
           "V": "1"
         }
        ]
         """);

    // Act
    Long resultado = client.obterPopulacao(1L);

    // Assert
    assertThat(resultado).isEqualTo(1L);
  }

  @Test
  void deveRetornarExcecaoQuandoCampoVNaoExistir() throws Exception {

    when(httpClient.send(any(), any())).thenReturn(response);

    when(response.statusCode()).thenReturn(200);

    when(response.body()).thenReturn("""
        [
          {
            "V": "Valor"
          },
          {
            "X": "1"
          }
        ]
        """);

    assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));
  }

  @Test
  void deveRetornarExcecaoQuandoCampoVIsNull() throws Exception {

    when(httpClient.send(any(), any())).thenReturn(response);

    when(response.statusCode()).thenReturn(200);

    when(response.body()).thenReturn("""
        [
          {
            "V": "Valor"
          },
          {
            "V":
          }
        ]
        """);

    assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));
  }
  
  @Test
  void deveRetornarExcecao() throws Exception {
    //Arrange
    when(httpClient.send(any(), any())).thenReturn(response);

    when(response.statusCode()).thenReturn(200);

    when(response.body())
    .thenReturn("""
        [
         {
           "V": "Valor"
         }
        ]
         """);

    // Assert
    assertThrows(RuntimeException.class, () -> client.obterPib(1L));
    assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));
  }

  @Test
  void deveRetornarErroNotHttp200() throws Exception {
    //Arrange
    when(httpClient.send(any(), any())).thenReturn(response);

    when(response.statusCode()).thenReturn(500);

    // Act
    RuntimeException exception = assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));

    // Assert
    assertThat(exception.getMessage()).contains("Erro da API IBGE SIDRA. HTTP 500. URL=https://api.teste/values/t/6579/n6/1/v/9324");
  }

  @Test
  void deveLancarExcecaoQuandoHttpClientFalhar() throws Exception {

    // Arrange
    when(httpClient.send(any(), any())).thenThrow(new IOException("Erro de conexão"));

    // Act
    RuntimeException exception = assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));

    // Assert
    assertThat(exception).hasCauseInstanceOf(IOException.class);
  }

  @Test
  void deveLancarExcecaoQuandoConexaoForInterrompida() throws Exception {

    // Arrange
    when(httpClient.send(any(), any())).thenThrow(new InterruptedException("Erro de conexão"));

    // Act
    RuntimeException exception = assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));

    // Assert
    assertThat(exception).hasCauseInstanceOf(InterruptedException.class);

  }

}
