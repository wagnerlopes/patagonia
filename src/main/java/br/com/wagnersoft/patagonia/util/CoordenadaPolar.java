package br.com.wagnersoft.patagonia.util;

import java.util.Objects;

public class CoordenadaPolar {

  private static final double RAIO_TERRA_KM = 6378.137;

  private Double latitude;

  private Double longitude;

  private Double declinacao;
  
  public record LatLonDTO(Double lat, Double lon) { };

  public CoordenadaPolar(Double latitude, Double longitude) {
    this.latitude = Objects.requireNonNullElse(latitude, 0.0);
    this.longitude = Objects.requireNonNullElse(longitude, 0.0);
    Geomagnetismo gm = new Geomagnetismo();
    gm.calculate(latitude, longitude);
    this.declinacao = gm.getDeclination();
  }
  
  public LatLonDTO pontoFinal(double azm, double distanciaKm) {

    double lat1 = Math.toRadians(latitude);
    
    double lon1 = Math.toRadians(longitude);

    double azv = magneticToTrue(azm, declinacao);

    double brng = Math.toRadians(azv);

    double angularDistance = distanciaKm / RAIO_TERRA_KM;

    double lat2 = Math.asin(Math.sin(lat1) * Math.cos(angularDistance) +
        Math.cos(lat1) * Math.sin(angularDistance) * Math.cos(brng));

    double lon2 = lon1 + Math.atan2(Math.sin(brng) * Math.sin(angularDistance) * Math.cos(lat1),
        Math.cos(angularDistance) - Math.sin(lat1) * Math.sin(lat2));

    return new LatLonDTO(Math.toDegrees(lat2), Math.toDegrees(lon2));
  }

  public static double magneticToTrue(double azm, double declinacao) {

    double result = azm + declinacao;

    while (result < 0) result += 360;

    while (result >= 360) result -= 360;

    return result;
  }

}
