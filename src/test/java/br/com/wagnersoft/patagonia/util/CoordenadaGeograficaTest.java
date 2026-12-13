package br.com.wagnersoft.patagonia.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CoordenadaGeograficaTest {

  private CoordenadaGeografica c;

  @BeforeEach
  void setup() {
    c = new CoordenadaGeografica(0, 0, 0);
  }

  @Test
  void calcularDistancia() {
    // Arrange
    CoordenadaGeografica o = new CoordenadaGeografica(1, 1, 0);

    // Act
    double dh = c.haversineDistance(o);
    double dv = c.vincentyDistance(o);

    //Assert
    assertThat(dh).isNotNull();
    assertThat(dv).isNotNull();
    assertThat(o.toString()).isEqualTo("Lat: 1,000000, Lon: 1,000000, Alt: 0,00 m");
    assertThat(Math.round(dh)).isEqualTo(157426);
    assertThat(Math.round(dv)).isEqualTo(156900);
  }

  @Test
  void calcularDistanciaMesmoPonto() {
    // Arrange
    CoordenadaGeografica o = new CoordenadaGeografica(0, 0, 0);

    // Act
    double dh = c.haversineDistance(o);
    double dv = c.vincentyDistance(o);

    //Assert
    assertThat(Math.round(dh)).isEqualTo(0);
    assertThat(Math.round(dv)).isEqualTo(0);
  }

  @Test
  void calcularDistanciaEquador() {
    // Arrange
    CoordenadaGeografica o = new CoordenadaGeografica(0, 1, 0);

    // Act
    double dh = c.haversineDistance(o);
    double dv = c.vincentyDistance(o);

    //Assert
    assertThat(Math.round(dh)).isEqualTo(111319);
    assertThat(Math.round(dv)).isEqualTo(111319);
  }

}
