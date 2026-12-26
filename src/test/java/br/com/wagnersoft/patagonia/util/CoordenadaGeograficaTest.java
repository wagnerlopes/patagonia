package br.com.wagnersoft.patagonia.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CoordenadaGeograficaTest {

  private CoordenadaGeografica c;

  @BeforeEach
  void setup() {
    c = new CoordenadaGeografica(0, 0, 0, "Origem");
  }

  @Test
  void calcularDistancia() {
    // Arrange
    CoordenadaGeografica o = new CoordenadaGeografica(1, 1, 0, "Destino");

    // Act
    double dh = c.calcularDistanciaHaversine(o);
    double dv = c.calcularDistanciaVincenty(o);

    //Assert
    assertThat(dh).isNotNull();
    assertThat(dv).isNotNull();
    assertThat(o.toString()).isEqualTo("Lat: 1,000000, Lon: 1,000000, Alt: 0,00 m, Descrição: Destino");
    assertThat(Math.round(dh)).isEqualTo(157250);
    assertThat(Math.round(dv)).isEqualTo(156900);
  }

  @Test
  void calcularDistanciaMesmoPonto() {
    // Arrange
    CoordenadaGeografica o = new CoordenadaGeografica(0, 0, 0, "Destino");

    // Act
    double dh = c.calcularDistanciaHaversine(o);
    double dv = c.calcularDistanciaVincenty(o);

    //Assert
    assertThat(Math.round(dh)).isEqualTo(0);
    assertThat(Math.round(dv)).isEqualTo(0);
  }

  @Test
  void calcularDistanciaEquador() {
    // Arrange
    CoordenadaGeografica o = new CoordenadaGeografica(0, 1, 0, "Destino");

    // Act
    double dh = c.calcularDistanciaHaversine(o);
    double dv = c.calcularDistanciaVincenty(o);

    //Assert
    assertThat(Math.round(dh)).isEqualTo(111195);
    assertThat(Math.round(dv)).isEqualTo(111319);
  }

}
