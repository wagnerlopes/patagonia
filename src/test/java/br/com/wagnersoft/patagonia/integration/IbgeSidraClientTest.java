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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.wagnersoft.patagonia.config.AppProperties;

@ExtendWith(MockitoExtension.class)
class IbgeSidraClientTest {

  @Mock
  private HttpClient httpClient;

  @Mock
  private @Nullable HttpResponse<Object> response;

  @Mock
  private AppProperties properties;

  @Mock
  private AppProperties.IbgeSidra ibge;

  @InjectMocks
  private IbgeSidraClient client;

  @BeforeEach
  void setup() {

    when(properties.getIbgeSidra()).thenReturn(ibge);

    when(ibge.getUrl()).thenReturn("https://api.teste");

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
    
    // Assert
    assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));
  }

  @Test
  void deveRetornarMapaVazioQuandoHttpClientFalhar() throws Exception {

    when(httpClient.send(any(), any())).thenThrow(new IOException("Erro de conexão"));

    assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));
  }

  @Test
  void deveRetornarMapaVazioQuandoConexaoInterrompida() throws Exception {

    when(httpClient.send(any(), any())).thenThrow(new InterruptedException("Erro de conexão"));

    assertThrows(RuntimeException.class, () -> client.obterPopulacao(1L));
  }
  
}
