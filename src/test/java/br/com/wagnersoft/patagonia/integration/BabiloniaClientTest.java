package br.com.wagnersoft.patagonia.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.Map;

import org.jspecify.annotations.Nullable;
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

  @Test
  void deveObterLocalidades() throws Exception {

    when(properties.getBabilonia())
    .thenReturn(babilonia);

    when(babilonia.getUrl())
    .thenReturn("https://api.teste");

    when(babilonia.getXApiKey())
    .thenReturn("123");

    when(httpClient.send(any(), any()))
    .thenReturn(response);

    when(response.statusCode())
    .thenReturn(200);

    when(response.body())
    .thenReturn("""
        {
          "35": "São Paulo",
          "19": "Campinas"
        }
        """);

    Map<Integer, String> resultado = client.obterLocalidades();

    assertEquals(2, resultado.size());
    assertEquals("São Paulo", resultado.get(35));
    assertEquals("Campinas", resultado.get(19));

  }

}
