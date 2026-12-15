package br.com.wagnersoft.patagonia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.wagnersoft.patagonia.integration.BabiloniaClient;

@ExtendWith(MockitoExtension.class)
class LocalidadeServiceTest {

  @Mock
  private BabiloniaClient client;

  @InjectMocks
  private LocalidadeService service;

  @Test
  void deveCarregarCache() {

    // Arrange
    Map<Integer, String> localidades = Map.of(35, "São Paulo", 19, "Campinas");

    when(client.obterLocalidades()).thenReturn(localidades);

    // Act
    service.initCache();

    // Assert
    assertEquals(2, service.mapAll().size());
    assertEquals("São Paulo", service.mapAll().get(35));
    assertEquals("Campinas", service.mapAll().get(19));
  }

}
