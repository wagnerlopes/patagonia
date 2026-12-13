package br.com.wagnersoft.patagonia.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.wagnersoft.patagonia.util.CoordenadaPolar.LatLonDTO;

public class CoordenadaPolarTest {

  private CoordenadaPolar p;

  @BeforeEach
  void setup() {
    p = new CoordenadaPolar(0.0, 0.0);
  }

  @Test
  void calcularPontoFinal() {
    // Arrange
    Double azm = 0.0;
    Double dist = 0.0;
    
    // Act
    LatLonDTO pf = p.pontoFinal(azm, dist);
    
    //Assert
    assertThat(pf).isNotNull();
    assertThat(pf.lat()).isNotNull();
    assertThat(pf.lon()).isNotNull();
  }

  @Test
  void magneticToTrue() {
    // Arrange
    Double azm = 360.0;
    
    // Act
    double azv = CoordenadaPolar.magneticToTrue(azm, 10.0);
    
    //Assert
    assertThat(azv).isEqualTo(10.0);
  }
  
}
