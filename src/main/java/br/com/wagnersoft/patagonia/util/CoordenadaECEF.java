package br.com.wagnersoft.patagonia.util;

/**
 * Coordenada cartesiana geocêntrica no sistema ECEF.
 *
 * Coordenadas expressas em metros.
 *
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
public record CoordenadaECEF(double x, double y, double z) {

  /**
   * Calcula a distância espacial entre duas coordenadas ECEF.
   *
   * @param outra coordenada de destino
   * @return distância em metros
   */
  public double calcularDistanciaEspacial(CoordenadaECEF outra) {

    double dx = outra.x() - this.x();
    double dy = outra.y() - this.y();
    double dz = outra.z() - this.z();

    return Math.hypot(Math.hypot(dx, dy), dz);
  }

}
