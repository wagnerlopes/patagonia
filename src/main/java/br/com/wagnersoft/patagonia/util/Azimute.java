package br.com.wagnersoft.patagonia.util;

import static java.util.Objects.requireNonNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Métodos para tratamento de azimute entre os pontos de origem e o destino.
 * <ul>
 *   <li>Calcula o azimute verdadeiro ou magnético da origem para o destino;</li>
 *   <li>Normaliza azimute para valores enttre 0 e 360 graus;</li>
 *   <li>Converte azimute verdadeiro para magnético;</li>
 *   <li>Converte azimute magnético para verdadeiro;</li>
 * </ul>
 * <p>Fórmula do azimute verdadeiro:<br/>
 *   <code>θ = atan2(sin(Δλ) * cos(ϕ2​), cos(ϕ1​) * sin(ϕ2​) − sin(ϕ1​) * cos(ϕ2​) *cos(Δλ))</code>
 *   <code>onde Δλ = λ2 ​− λ1​</code>
 * </p>
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
public class Azimute {

  private static final Logger LOGGER = LoggerFactory.getLogger(Azimute.class);

  private final CoordenadaGeografica origem;

  private final CoordenadaGeografica destino;

  private Geomagnetismo gm;

  public Azimute(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    this.origem = requireNonNull(origem, "Origem obrigatória");
    this.destino = requireNonNull(destino, "Destino obrigatório");
    this.gm = new Geomagnetismo(origem.getLatitude(), origem.getLongitude());
    LOGGER.debug("Origem: {} - Destino: {}", origem, destino);
  }

  public String toString() {
    return String.format("Coor1: %.6f, %.6f%nCoor2: %.6f, %.6f%nDM: %.6f°%nAzV: %.1f°%nAzM: %.1f°%n", origem.getLatitude(), origem.getLongitude(), destino.getLatitude(), destino.getLongitude(), gm.getDeclination(), this.calcularAzimuteVerdadeiro(), this.calcularAzimuteMagnetico());
  }

  /** Retorna o azimute verdadeiro da origem até o destino.
   * 
   * @return azimute verdadeiro em graus decimais.
   */
  public double calcularAzimuteVerdadeiro() {

    double phi1 = Math.toRadians(origem.getLatitude());
    double phi2 = Math.toRadians(destino.getLatitude());

    double deltaLon = Math.toRadians(destino.getLongitude() - origem.getLongitude());

    double x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(deltaLon);
    double y = Math.sin(deltaLon) * Math.cos(phi2);

    double azv = Math.toDegrees(Math.atan2(y, x));

    LOGGER.debug("Azimute Verdadeiro (RAW): {}", String.format("%.3f°", azv));

    return normalizar(azv);
  }

  /** Retorna o azimute magnético da origem ate o destino.
   * 
   * @return azimute magnético emgraus decimais
   */
  public double calcularAzimuteMagnetico() {
    double azM = this.calcularAzimuteVerdadeiro() - gm.getDeclination();
    LOGGER.debug("Azimute Magnético (RAW): {}", String.format("%.3f°", azM));
    return normalizar(azM);
  }

  public double obterDeclinacaoMagnetica() {
    return gm.getDeclination();
  }

  /** Retorna as informações de geomagnetismo da origem.
   * 
   * @return string contendo informações geomagnéticas
   */
  public String obterGeomagnetismo() {
    return gm.toString();
  }

  /** Azimute entre 0 e 360 graus.
   * 
   * @param graus azimute em graus decimais
   * @return azimute normalizado
   */
  public static double normalizar(double graus) {
    return (graus % 360.0 + 360.0) % 360.0;
  }

  /**
   * Converte azimute magnético em verdadeiro.
   *
   * @param azm azimute magnético em graus
   * @param declinacao declinação magnética em graus
   * @return azimute verdadeiro em graus
   */
  public static double converterMagneticoParaVerdadeiro(double azm, double declinacao) {
    return normalizar(azm + declinacao);
  }  


  /**
   * Converte azimute verdadeiro em magnético.
   *
   * @param azv azimute verdadeiro em graus
   * @param declinacao declinação magnética em graus
   * @return azimute magnético em graus
   */
  public static double converterVerdadeiroParaMagnetico(double azv, double declinacao) {
    return normalizar(azv - declinacao);
  }

}
