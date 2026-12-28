package br.com.wagnersoft.patagonia.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.wagnersoft.patagonia.geomagnetismo.GeomagnetismoService;
import br.com.wagnersoft.patagonia.util.Azimute;
import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;

class GeodesiaServiceTest {

  private static final double TOLERANCIA_DISTANCIA = 1e-3;

  private static final double TOLERANCIA_AZIMUTE = 1e-9;

  private GeodesiaService geoSvc;

  private GeomagnetismoService gmSvc;

  private CoordenadaGeografica origem;

  private CoordenadaGeografica destino;

  @BeforeEach
  void setup() {

    gmSvc = new GeomagnetismoService();

    geoSvc = new GeodesiaService(gmSvc);

    origem = new CoordenadaGeografica(-23.5, -47.5, 600.0, "Origem");

    destino = new CoordenadaGeografica(-23.4, -46.5, 700.0, "Destino");
  }

  @Test
  @DisplayName("Deve calcular a distância utilizando Haversine")
  void deveCalcularDistanciaHaversine() {

    // Arrange
    double esperado = origem.calcularDistanciaHaversine(destino);

    // Act
    double resultado =
        geoSvc.calcularDistanciaHaversine(origem, destino);

    // Assert
    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA_DISTANCIA));
  }

  @Test
  @DisplayName("Deve calcular a distância utilizando Vincenty")
  void deveCalcularDistanciaVincenty() {

    // Arrange
    double esperado = origem.calcularDistanciaVincenty(destino);

    // Act
    double resultado = geoSvc.calcularDistanciaVincenty(origem, destino);

    // Assert
    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA_DISTANCIA));
  }

  @Test
  @DisplayName("Deve calcular a distância espacial utilizando ECEF")
  void deveCalcularDistanciaEspacial() {

    // Arrange
    double esperado = origem.calcularDistanciaEspacial(destino);

    // Act
    double resultado = geoSvc.calcularDistanciaEspacial(origem, destino);

    // Assert
    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA_DISTANCIA));
  }

  @Test
  @DisplayName("Deve calcular o azimute verdadeiro")
  void deveCalcularAzimuteVerdadeiro() {

    // Arrange
    double esperado = new Azimute(origem, destino).calcularAzimuteVerdadeiro();

    // Act
    double resultado = geoSvc.calcularAzimuteVerdadeiro(origem, destino);

    // Assert
    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA_AZIMUTE));
  }

  @Test
  @DisplayName("Deve calcular o azimute magnético")
  void deveCalcularAzimuteMagnetico() {

    // Arrange
    double dm = gmSvc.obterDeclinacaoMagnetica(origem);
    
    double dmHoje = gmSvc.obterDeclinacaoMagnetica(origem, LocalDate.now());

    double esperado = Azimute.paraMagnetico(new Azimute(origem, destino).calcularAzimuteVerdadeiro(), dm);

    // Act
    double resultado = geoSvc.calcularAzimuteMagnetico(origem, destino);

    // Assert
    assertThat(resultado).isCloseTo(esperado, offset(TOLERANCIA_AZIMUTE));
    assertThat(dmHoje).isNotNull();
  }

  @Test
  @DisplayName("Deve consultar informações de geomagnetismo")
  void deveConsultarGeomagnetismo() {

    // Act
    String resultado = geoSvc.obterInformacoesGeomagneticas(origem);

    // Assert
    assertThat(resultado).isNotNull().isNotBlank();
  }
}
