package br.com.wagnersoft.patagonia.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AzimuteTest {

  private Azimute azm;
  
  @BeforeEach
  void setup() {
    CoordenadaGeografica origem = new CoordenadaGeografica(-23.166864, -47.061320, "Origem");
    CoordenadaGeografica destino = new CoordenadaGeografica(-23.2310352, -46.9986411, "Destino");
    azm = new Azimute(origem, destino);
  }

  @Test
  void deveCalcularAzimuteVerdadeiro() {

    // Arrange
    Long esperado = 138L;
    
    // Act
    Double resultado = azm.calcularAzimuteVerdadeiro();
    
    // Assert
    assertThat(Math.round(resultado)).isEqualTo(esperado);
  }

}
