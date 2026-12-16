package br.com.wagnersoft.patagonia.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.wagnersoft.patagonia.config.AppProperties;

@ExtendWith(MockitoExtension.class)
class BabiloniaClientTest {

  @Mock
  private HttpClient httpClient;

  @Mock
  private @Nullable HttpResponse<Object> response;

  @Mock
  private AppProperties properties;

  @Mock
  private AppProperties.Babilonia babilonia;

  @InjectMocks
  private BabiloniaClient client;

  @BeforeEach
  void setup() {

    when(properties.getBabilonia()).thenReturn(babilonia);

    when(babilonia.getUrl()).thenReturn("https://api.teste");

    when(babilonia.getXApiKey()).thenReturn("123");
  }

  @Test
  void deveObterLocalidades() throws Exception {
    //Arrange
    when(httpClient.send(any(), any())).thenReturn(response);

    when(response.statusCode()).thenReturn(200);

    when(response.body())
    .thenReturn("""
        {
          "35": "São Paulo",
          "19": "Campinas"
        }
        """);
    
    // Act
    Map<Integer, String> resultado = client.obterLocalidades();

    // Assert
    assertThat(resultado.size()).isEqualTo(2);
    assertThat(resultado.get(19)).isEqualTo("Campinas");
    assertThat(resultado.get(35)).isEqualTo("São Paulo");
  }

  @Test
  void deveRetornarMapaVazioQuandoHttpClientFalhar() throws Exception {

    when(httpClient.send(any(), any())).thenThrow(new IOException("Erro de conexão"));

    Map<Integer, String> resultado = client.obterLocalidades();

    assertThat(resultado).isEmpty();
  }

  @Test
  void deveRetornarMapaVazioQuandoConexaoInterrompida() throws Exception {

      when(httpClient.send(any(), any())).thenThrow(new InterruptedException());

      Map<Integer, String> resultado = client.obterLocalidades();

      assertThat(resultado).isEmpty();
      assertThat(Thread.currentThread().isInterrupted()).isTrue();

      Thread.interrupted(); // limpa o flag para não afetar outros testes
  }
  
  @Test
  void deveRetornarMapaVazioQuandoNotHttp200() throws Exception {

    when(httpClient.send(any(), any())).thenReturn(response);

    when(response.statusCode()).thenReturn(500);

    Map<Integer, String> resultado = client.obterLocalidades();

    assertThat(resultado).isEmpty();
  }
  
  @Test
  void deveRetornarMapaVazioQuandoJsonInvalido() throws Exception {

      when(httpClient.send(any(), any())).thenReturn(response);

      when(response.statusCode()).thenReturn(200);

      when(response.body()).thenReturn("json invalido");

      Map<Integer, String> resultado = client.obterLocalidades();

      assertThat(resultado).isEmpty();
  }
  
}
