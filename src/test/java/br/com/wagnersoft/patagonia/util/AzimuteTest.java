package br.com.wagnersoft.patagonia.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AzimuteTest {

  private static final double TOLERANCIA = 1e-9;

  private Azimute azimute;

  @BeforeEach
  void setup() {

    CoordenadaGeografica origem =
        new CoordenadaGeografica(
            -23.166864,
            -47.061320,
            "Origem"
            );

    CoordenadaGeografica destino =
        new CoordenadaGeografica(
            -23.2310352,
            -46.9986411,
            "Destino"
            );

    azimute = new Azimute(origem, destino);
  }

  @Test
  @DisplayName("Deve calcular azimute verdadeiro entre coordenadas conhecidas")
  void deveCalcularAzimuteVerdadeiro() {

    double resultado = azimute.calcularAzimuteVerdadeiro();

    assertThat(resultado).isBetween(0.0, 360.0);

    assertThat(resultado).isCloseTo(138.0, offset(0.5));
  }

  @ParameterizedTest
  @CsvSource({
    "0.0, 0.0, 1.0, 0.0, 0.0",
    "0.0, 0.0, 0.0, 1.0, 90.0",
    "0.0, 0.0, -1.0, 0.0, 180.0",
    "0.0, 0.0, 0.0, -1.0, 270.0"
  })
  @DisplayName("Deve calcular azimutes nas direções cardeais")
  void deveCalcularAzimutesCardeais(
      double lat1,
      double lon1,
      double lat2,
      double lon2,
      double esperado) {

    CoordenadaGeografica origem = new CoordenadaGeografica(lat1, lon1, "origem");

    CoordenadaGeografica destino = new CoordenadaGeografica(lat2, lon2, "destino");

    double resultado = new Azimute(origem, destino).calcularAzimuteVerdadeiro();

    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA));
  }

  @ParameterizedTest
  @CsvSource({
    "0.0, 0.0",
    "90.0, 90.0",
    "180.0, 180.0",
    "270.0, 270.0",
    "360.0, 0.0",
    "450.0, 90.0",
    "-90.0, 270.0",
    "-180.0, 180.0",
    "-360.0, 0.0",
    "720.0, 0.0",
    "-450.0, 270.0"
  })
  @DisplayName("Deve normalizar azimutes para o intervalo de 0 a 360 graus")
  void deveNormalizarAzimute(double graus, double esperado) {

    double resultado = Azimute.normalizar(graus);

    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA));
  }

  @ParameterizedTest
  @CsvSource({
    "90.0, -15.0, 75.0",
    "90.0, 15.0, 105.0",
    "350.0, 20.0, 10.0",
    "10.0, -20.0, 350.0"
  })
  @DisplayName("Deve converter azimute magnético para verdadeiro")
  void deveConverterParaVerdadeiro(double azm, double declinacao, double esperado) {

    double resultado = Azimute.paraVerdadeiro(azm, declinacao);

    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA));
  }

  @ParameterizedTest
  @CsvSource({
    "90.0, -15.0, 105.0",
    "90.0, 15.0, 75.0",
    "10.0, 20.0, 350.0",
    "350.0, -20.0, 10.0"
  })
  @DisplayName("Deve converter azimute verdadeiro para magnético")
  void deveConverterParaMagnetico(
      double azv,
      double declinacao,
      double esperado) {

    double resultado = Azimute.paraMagnetico(azv, declinacao);

    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA));
  }

  @Test
  @DisplayName("Deve preservar azimute após conversões inversas")
  void devePreservarAzimuteAposConversoes() {

    double azimuteOriginal = 135.5;
    double declinacao = -21.6;

    double magnetico = Azimute.paraMagnetico(azimuteOriginal, declinacao);

    double verdadeiro = Azimute.paraVerdadeiro(magnetico, declinacao);

    assertThat(verdadeiro).isCloseTo(azimuteOriginal, offset(TOLERANCIA));
  }

  @Test
  @DisplayName("Deve rejeitar origem nula")
  void deveRejeitarOrigemNula() {

    CoordenadaGeografica destino = new CoordenadaGeografica(0.0, 0.0, "destino");

    assertThatThrownBy(() -> new Azimute(null, destino))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("Origem obrigatória");
  }

  @Test
  @DisplayName("Deve rejeitar destino nulo")
  void deveRejeitarDestinoNulo() {

    CoordenadaGeografica origem = new CoordenadaGeografica(0.0, 0.0, "origem");

    assertThatThrownBy(() -> new Azimute(origem, null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("Destino obrigatório");
  }

  @Test
  @DisplayName("Deve rejeitar cálculo entre coordenadas coincidentes")
  void deveRejeitarCoordenadasCoincidentes() {

    CoordenadaGeografica ponto = new CoordenadaGeografica(-23.5, -47.5, "origem");

    assertThatThrownBy(() -> new Azimute(ponto, ponto).calcularAzimuteVerdadeiro())
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("pontos coincidentes");
  }

  @ParameterizedTest
  @CsvSource({
      "NaN",
      "Infinity",
      "-Infinity"
  })
  @DisplayName("Deve rejeitar azimutes não finitos")
  void deveRejeitarAzimutesInvalidos(double graus) {

      assertThatThrownBy(() -> Azimute.normalizar(graus)).isInstanceOf(IllegalArgumentException.class);
  }  

}