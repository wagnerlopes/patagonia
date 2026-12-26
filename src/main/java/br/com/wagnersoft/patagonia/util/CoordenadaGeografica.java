package br.com.wagnersoft.patagonia.util;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Coordenada geográfica de um ponto.
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Getter
@EqualsAndHashCode
public final class CoordenadaGeografica {

  private static final Logger LOGGER = LoggerFactory.getLogger(CoordenadaGeografica.class);

  /** raio médio terrestre para cálculo Haversine */
  private static final double RAIO_MEDIO_TERRA = 6_371_008.8;

  // Parâmetros do Elipsóide WGS84

  /** achatamento  terrestre */
  private static final double ACHATAMENTO = 1.0 / 298.257223563;

  /** semi-eixo equatorial */
  private static final double RAIO_TERRA = 6_378_137.0;  

  /** semi-eixo polar */
  private static final double RAIO_POLAR = (1.0 - ACHATAMENTO) * RAIO_TERRA;

  /** fator de conversão de graus para radiano */
  private static final double TO_RADIANS = Math.PI / 180.0;

  // Constantes para controle da  convergência
  private static final double TOLERANCIA_VINCENTY = 1e-12;

  private static final int MAX_ITERACOES_VINCENTY = 100;

  @DecimalMin(value = "-90.0", message = "A latitude deve ser maior ou igual a -90.0")
  @DecimalMax(value = "90.0", message = "A latitude deve ser menor ou igual a 90.0")
  private final double latitude;

  @DecimalMin(value = "-180.0", message = "A longitude deve ser maior ou igual a -180.0")
  @DecimalMax(value = "180.0", message = "A longitude deve ser menor ou igual a 180.0")
  private final double longitude;

  /** altitude em metros. */
  private final double altitude;

  private final String descricao;

  @JsonCreator
  public CoordenadaGeografica(
      @JsonProperty("latitude") double latitude,
      @JsonProperty("longitude") double longitude,
      @JsonProperty("altitude") double altitude,
      @JsonProperty("descricao") String descricao) {

    if (!Double.isFinite(latitude) || latitude < -90.0 || latitude > 90.0) {
      throw new IllegalArgumentException("Latitude inválida: " + latitude);
    }

    if (!Double.isFinite(longitude) || longitude < -180.0 || longitude > 180.0) {
      throw new IllegalArgumentException("Longitude inválida: " + longitude);
    }

    if (!Double.isFinite(altitude)) {
      throw new IllegalArgumentException("Altitude inválida: " + altitude);
    }

    this.latitude = latitude;
    this.longitude = longitude;
    this.altitude = altitude;
    this.descricao = descricao;
  }

  /** Construtor com latitude, longitude e altitude = 0 metros.
   * @param latitude graus decimais
   * @param longitude graus decimais
   * @param descricao texto descritivo da coordenada
   */
  public CoordenadaGeografica(double latitude, double longitude, String descricao) {
    this(latitude, longitude, 0.0, descricao);
  }

  @Override
  public String toString() {
    return String.format(Locale.forLanguageTag("pt-BR"), "Lat: %.6f, Lon: %.6f, Alt: %.2f m, Descrição: %s", latitude, longitude, altitude, descricao);
  }

  /**
   * Calcula a distância entre esta coordenada e outra usando a fórmula de Haversine.
   * 
   * @param outra coordenada de destino
   * @return distância em metros
   */
  public double calcularDistanciaHaversine(CoordenadaGeografica outra) {

    LOGGER.debug("Origem -> {}", this);
    LOGGER.debug("Destino -> {}", outra);

    double lat1 = this.latitude * TO_RADIANS;
    double lon1 = this.longitude * TO_RADIANS;
    double lat2 = outra.latitude * TO_RADIANS;
    double lon2 = outra.longitude * TO_RADIANS;

    double dLat = lat2 - lat1;
    double dLon = lon2 - lon1;

    double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);

    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

    double distanciaSuperficie = RAIO_MEDIO_TERRA * c;

    // Considera diferença de altitude
    double dAlt = outra.altitude - this.altitude;

    double distancia = Math.sqrt(distanciaSuperficie * distanciaSuperficie + dAlt * dAlt);

    LOGGER.info("Distância (Haversine): {} m", distancia);
    return distancia;
  }

  /**
   * Calcula a distância entre esta coordenada e outra usando a fórmula de Vincenty.
   * 
   * Quando o cálculo não converge após n interações finaliza com uma mensagem de erro.
   * 
   * @param outra coordenada de destino
   * @return distância em metros
   */
  public double calcularDistanciaVincenty(CoordenadaGeografica outra) {

    LOGGER.debug("Origem -> {}", this);
    LOGGER.debug("Destino -> {}", outra);

    double lat1 = this.latitude * TO_RADIANS;
    double lon1 = this.longitude * TO_RADIANS;
    double lat2 = outra.latitude * TO_RADIANS;
    double lon2 = outra.longitude * TO_RADIANS;

    double L = lon2 - lon1;

    double U1 = Math.atan((1 - ACHATAMENTO) * Math.tan(lat1));
    double U2 = Math.atan((1 - ACHATAMENTO) * Math.tan(lat2));

    double sinU1 = Math.sin(U1);
    double cosU1 = Math.cos(U1);
    double sinU2 = Math.sin(U2);
    double cosU2 = Math.cos(U2);

    double lambda = L, lambdaPrev;
    double sinSigma, cosSigma, sigma, cosSqAlpha, cos2SigmaM;

    // Verifica se os pontos são coincidentes
    if (Double.compare(this.latitude, outra.latitude) == 0
        && Double.compare(this.longitude, outra.longitude) == 0) {
      return 0.0; 
    }

    // Inicia cálculo da convergência
    int iteracoes = 0;
    boolean convergiu = false;

    do {

      double sinLambda = Math.sin(lambda);
      double cosLambda = Math.cos(lambda);

      sinSigma = Math.sqrt((cosU2 * sinLambda) * (cosU2 * sinLambda) +
          (cosU1 * sinU2 - sinU1 * cosU2 * cosLambda) * (cosU1 * sinU2 - sinU1 * cosU2 * cosLambda));

      // Caso excepcional no cáculo
      if (sinSigma == 0.0) {
        throw new ArithmeticException("Configuração geodésica singular no algoritmo de Vincenty.");
      }

      cosSigma = sinU1 * sinU2 + cosU1 * cosU2 * cosLambda;
      sigma = Math.atan2(sinSigma, cosSigma);

      double sinAlpha = cosU1 * cosU2 * sinLambda / sinSigma;
      cosSqAlpha = 1 - sinAlpha * sinAlpha;
      cos2SigmaM = cosSigma - 2 * sinU1 * sinU2 / cosSqAlpha;

      if (Double.isNaN(cos2SigmaM)) cos2SigmaM = 0; // equador

      double C = ACHATAMENTO / 16 * cosSqAlpha * (4 + ACHATAMENTO * (4 - 3 * cosSqAlpha));

      lambdaPrev = lambda;
      lambda = L + (1 - C) * ACHATAMENTO * sinAlpha * (sigma + C * sinSigma * (cos2SigmaM + C * cosSigma * (-1 + 2 * cos2SigmaM * cos2SigmaM)));

      iteracoes++;

      // Verifica se foi alcançada a convergência
      convergiu = Double.isFinite(lambda) && Math.abs(lambda - lambdaPrev) <= TOLERANCIA_VINCENTY;

    } while (!convergiu && iteracoes < MAX_ITERACOES_VINCENTY);

    // Caso não alcace a convergência
    if (!convergiu) {
      LOGGER.warn("Vincenty não convergiu após {} iterações. Origem: {}, Destino: {}", iteracoes, this, outra);
      throw new ArithmeticException("Falha na convergência do algoritmo de Vincenty.");
    }

    // Cálculo prossegue após alcançar a convergência
    double uSq = cosSqAlpha * (RAIO_TERRA * RAIO_TERRA - RAIO_POLAR * RAIO_POLAR) / (RAIO_POLAR * RAIO_POLAR);
    double A = 1 + uSq / 16384 * (4096 + uSq * (-768 + uSq * (320 - 175 * uSq)));
    double B = uSq / 1024 * (256 + uSq * (-128 + uSq * (74 - 47 * uSq)));
    double deltaSigma = B * sinSigma * (cos2SigmaM + B / 4 *
        (cosSigma * (-1 + 2 * cos2SigmaM * cos2SigmaM) - B / 6 * cos2SigmaM * (-3 + 4 * sinSigma * sinSigma) * (-3 + 4 * cos2SigmaM * cos2SigmaM)));

    double distancia = RAIO_POLAR * A * (sigma - deltaSigma);

    LOGGER.info("Distância (Vicenty): {} m", distancia);
    return distancia;
  }

  /**
   * Calcula a distância espacial em linha reta entre duas coordenadas geodésicas WGS84.
   *
   * Considera as altitudes elipsoidais.
   *
   * @param outra coordenada de destino
   * @return distância espacial em metros
   */
  public double calcularDistanciaEspacial(CoordenadaGeografica outra) {

    CoordenadaECEF origem = this.converterParaECEF();

    CoordenadaECEF destino = outra.converterParaECEF();

    double distancia = origem.calcularDistanciaEspacial(destino);

    LOGGER.debug("Distância espacial ECEF: {} m", distancia);

    return distancia;
  }

  /**
   * Converte coordenadas geodésicas WGS84 para coordenadas cartesianas geocêntricas ECEF.
   *
   * @return coordenada ECEF em metros
   */
  public CoordenadaECEF converterParaECEF() {

    double phi = Math.toRadians(latitude);
    double lambda = Math.toRadians(longitude);

    double sinPhi = Math.sin(phi);
    double cosPhi = Math.cos(phi);

    double sinLambda = Math.sin(lambda);
    double cosLambda = Math.cos(lambda);

    // Primeira excentricidade ao quadrado
    double e2 = ACHATAMENTO * (2.0 - ACHATAMENTO);

    // Raio de curvatura na primeira vertical
    double N = RAIO_TERRA / Math.sqrt(1.0 - e2 * sinPhi * sinPhi);

    double x = (N + altitude) * cosPhi * cosLambda;

    double y = (N + altitude) * cosPhi * sinLambda;

    double z = (N * (1.0 - e2) + altitude) * sinPhi;

    return new CoordenadaECEF(x, y, z);
  }

  /**
   * Calcula a coordenada de destino a partir de um azimute verdadeiro e de uma distância.
   *
   * Utiliza o modelo esférico da Terra.
   *
   * @param azimuteVerdadeiro graus decimais
   * @param distanciaMetros distância em metros
   * @return coordenada geográfica de destino
   */
  public CoordenadaGeografica calcularDestino(double azimuteVerdadeiro, double distanciaMetros) {

    if (!Double.isFinite(azimuteVerdadeiro)) {
      throw new IllegalArgumentException("Azimute inválido");
    }

    if (!Double.isFinite(distanciaMetros) || distanciaMetros < 0) {
      throw new IllegalArgumentException("Distância inválida");
    }

    double lat1 = Math.toRadians(latitude);
    double lon1 = Math.toRadians(longitude);

    double az = Math.toRadians(Azimute.normalizar(azimuteVerdadeiro));

    double distanciaAngular = distanciaMetros / RAIO_MEDIO_TERRA;

    double lat2 =
        Math.asin(Math.sin(lat1) * Math.cos(distanciaAngular) +
            Math.cos(lat1) * Math.sin(distanciaAngular) *
            Math.cos(az)
            );

    double lon2 = lon1 + Math.atan2(
        Math.sin(az) * Math.sin(distanciaAngular) * Math.cos(lat1),
        Math.cos(distanciaAngular) - Math.sin(lat1) * Math.sin(lat2)
        );

    double latitudeDestino = Math.toDegrees(lat2);

    double longitudeDestino = Math.toDegrees(lon2);

    // Normaliza longitude para [-180, 180)
    longitudeDestino = ((longitudeDestino + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;

    return new CoordenadaGeografica(latitudeDestino, longitudeDestino, "Ponto de destino");
  }  

}
