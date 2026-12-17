package br.com.wagnersoft.patagonia.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.wagnersoft.patagonia.integration.IbgeSidraClient;

@ExtendWith(MockitoExtension.class)
class IbgeServiceTest {

  @Mock
  private IbgeSidraClient client;

  @InjectMocks
  private IbgeService service;

  @Test
  void deveObterPib() {

    // Arrange
    when(client.obterPib(anyLong())).thenReturn(1.0);

    // Act
    Double pib1 = service.obterPib(1L);
    Double pib2 = service.obterPib(1L);

    // Assert
    assertThat(pib1).isEqualTo(1.0);
    assertThat(pib1).isEqualTo(pib2);
    verify(client).obterPib(1L);
  }

  @Test
  void deveObterPopulacao() {

    // Arrange
    when(client.obterPopulacao(anyLong())).thenReturn(1L);

    // Act
    Long pop1 = service.obterPopulacao(1L);
    Long pop2 = service.obterPopulacao(1L);

    // Assert
    assertThat(pop1).isEqualTo(1L);
    assertThat(pop1).isEqualTo(pop2);
    verify(client).obterPopulacao(1L);
  }
  
}
