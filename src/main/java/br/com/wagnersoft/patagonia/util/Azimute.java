package br.com.wagnersoft.patagonia.util;

import static java.util.Objects.requireNonNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 
 * Calcula o azimute verdadeiro ou magnético do ponto 1 para o ponto 2.
 * 
 * <p>A fórmula utiliza as coordenadas geográficas dos pontos informados.</p>
 *
 * <p>
 * <code>Fórmula: θ = atan2(sin(Δλ) * cos(ϕ2​), cos(ϕ1​) * sin(ϕ2​) − sin(ϕ1​) * cos(ϕ2​) *cos(Δλ))</code>
 * <code>onde Δλ = λ2​−λ1​</code>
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

  public static double normalizarAzimute(double graus) {
    return (graus % 360.0 + 360.0) % 360.0;
  }

  public double getAzimuteVerdadeiro() {

    double phi1 = Math.toRadians(origem.getLatitude());
    double phi2 = Math.toRadians(destino.getLatitude());
    double deltaLon = Math.toRadians(destino.getLongitude() - origem.getLongitude());

    double x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(deltaLon);
    double y = Math.sin(deltaLon) * Math.cos(phi2);
    double azV = Math.toDegrees(Math.atan2(y, x));

    LOGGER.debug("Azimute Verdadeiro (RAW): {}", String.format("%.3f°", azV));

    return Azimute.normalizarAzimute(azV);
  }

  public String toString() {
    return String.format("Coor1: %.6f, %.6f%nCoor2: %.6f, %.6f%nDM: %.6f°%nAzV: %.1f°%nAzM: %.1f°%n", origem.getLatitude(), origem.getLongitude(), destino.getLatitude(), destino.getLongitude(), gm.getDeclination(), this.getAzimuteVerdadeiro(), this.getAzimuteMagnetico());
  }

  public double getAzimuteMagnetico() {
    double azM = this.getAzimuteVerdadeiro() - gm.getDeclination();
    LOGGER.debug("Azimute Magnético (RAW): {}", String.format("%.3f°", azM));
    return Azimute.normalizarAzimute(azM);
  }

  public String getGeomagnetismoInfo() {
    return gm.toString();
  }

}
