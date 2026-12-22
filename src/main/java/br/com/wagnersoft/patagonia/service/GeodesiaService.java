package br.com.wagnersoft.patagonia.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.com.wagnersoft.patagonia.util.Azimute;
import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;

/**
 * Serviço responsável por acessar utilitários de cálculo de distância, azimutes e coordenadas.
 *
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Service
public class GeodesiaService {

  private static final Logger LOGGER = LoggerFactory.getLogger(GeodesiaService.class);

  public Double calcularDistância1(Double lat1, Double lon1, Double alt1, Double lat2, Double lon2, Double alt2) {
    Double distancia = new CoordenadaGeografica(lat1, lon1, alt1).haversineDistance(new CoordenadaGeografica(lat2, lon2, alt2));
    LOGGER.debug("{}", distancia);
    return distancia;
  }

  public Double calcularDistância2(Double lat1, Double lon1, Double alt1, Double lat2, Double lon2, Double alt2) {
    Double distancia = new CoordenadaGeografica(lat1, lon1, alt1).vincentyDistance(new CoordenadaGeografica(lat2, lon2, alt2));
    LOGGER.debug("{}", distancia);
    return distancia;
  }
  
  public Double calcularAzm(Double lat1, Double lon1, Double lat2, Double lon2) {
    Double azm = new Azimute(lat1, lon1, lat2, lon2).getAzimuteMagnetico();
    LOGGER.debug("{}", azm);
    return azm;
  }

  public Double calcularAzv(Double lat1, Double lon1, Double lat2, Double lon2) {
    Double azv = new Azimute(lat1, lon1, lat2, lon2).getAzimuteVerdadeiro();
    LOGGER.debug("{}", azv);
    return azv;
  }

  public String geomagnetismoInfo(Double lat1, Double lon1, Double lat2, Double lon2) {
    return new Azimute(lat1, lon1, lat2, lon2).getGeomagnetismoInfo();
  }

}
