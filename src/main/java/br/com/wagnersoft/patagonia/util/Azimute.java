package br.com.wagnersoft.patagonia.util;

import static java.util.Objects.requireNonNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Métodos para tratamento de azimute entre os pontos de origem e o destino.
 * <ul>
 *   <li>Calcula o azimute verdadeiro da origem para o destino;</li>
 *   <li>Normaliza azimute para valores enttre 0 e 360 graus;</li>
 *   <li>Converte azimute verdadeiro para magnético;</li>
 *   <li>Converte azimute magnético para verdadeiro;</li>
 * </ul>
 * <p>Fórmula do <strong>Azimute Verdadeiro</strong>:<br/>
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

  public Azimute(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    this.origem = requireNonNull(origem, "Origem obrigatória");
    this.destino = requireNonNull(destino, "Destino obrigatório");
    LOGGER.debug("Origem: {} - Destino: {}", origem, destino);
  }

  public String toString() {
    return String.format("Origem: %.6f, %.6f%nDestino: %.6f, %.6f%nAZV: %.1f°", origem.getLatitude(), origem.getLongitude(), destino.getLatitude(), destino.getLongitude(), this.calcularAzimuteVerdadeiro());
  }

  /** Retorna o azimute verdadeiro da origem até o destino.
   * 
   * @return azimute verdadeiro em graus decimais.
   */
  public double calcularAzimuteVerdadeiro() {

    if (origem.getLatitude() == destino.getLatitude() &&
        origem.getLongitude() == destino.getLongitude()) {

      throw new IllegalArgumentException("Não é possível calcular o azimute entre pontos coincidentes.");
    }    
    
    double phi1 = Math.toRadians(origem.getLatitude());
    double phi2 = Math.toRadians(destino.getLatitude());

    double deltaLon = Math.toRadians(destino.getLongitude() - origem.getLongitude());

    double x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(deltaLon);
    double y = Math.sin(deltaLon) * Math.cos(phi2);

    double azv = Math.toDegrees(Math.atan2(y, x));

    LOGGER.debug("Azimute Verdadeiro (RAW): {}", String.format("%.3f°", azv));

    return normalizar(azv);
  }

  /** Azimute entre 0 e 360 graus.
   * 
   * @param graus azimute em graus decimais
   * @return azimute normalizado
   */
  public static double normalizar(double graus) {
    if (!Double.isFinite(graus)) {
      throw new IllegalArgumentException("Azimute deve ser um valor finito: " + graus);
    }
    return (graus % 360.0 + 360.0) % 360.0;
  }

  /**
   * Converte azimute magnético em verdadeiro.
   *
   * @param azm azimute magnético em graus
   * @param declinacao declinação magnética em graus
   * @return azimute verdadeiro em graus
   */
  public static double paraVerdadeiro(double azm, double declinacao) {
    return normalizar(azm + declinacao);
  }  


  /**
   * Converte azimute verdadeiro em magnético.
   *
   * @param azv azimute verdadeiro em graus
   * @param declinacao declinação magnética em graus
   * @return azimute magnético em graus
   */
  public static double paraMagnetico(double azv, double declinacao) {
    return normalizar(azv - declinacao);
  }

}
