package br.com.wagnersoft.patagonia.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AzimuteTest {

  private Azimute a;
  
  @BeforeEach
  void setup() {
    CoordenadaGeografica origem = new CoordenadaGeografica(-23.166864, -47.061320, "Origem");
    CoordenadaGeografica destino = new CoordenadaGeografica(-23.2310352, -46.9986411, "Destino");
    a = new Azimute(origem, destino);
  }

  @Test
  void deveCalcularAzimuteVerdadeiro() {

    // Arrange
    Long azv = 138L;
    
    // Act
    Double az = a.calcularAzimuteVerdadeiro();
    System.out.println(a.toString());
    a.obterGeomagnetismo();
    
    // Assert
    assertThat(Math.round(az)).isEqualTo(azv);
  }

  @Test
  void deveCalcularAzimuteMagnetico() {

    // Arrange
    Long azm = 160L;

    // Act
    Double az = a.calcularAzimuteMagnetico();

    // Assert
    assertThat(Math.round(az)).isEqualTo(azm);
  }

}
