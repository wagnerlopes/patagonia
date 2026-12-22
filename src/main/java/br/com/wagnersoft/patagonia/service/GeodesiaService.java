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

  public Double calcularDistanciaHaversine(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    Double distancia = new CoordenadaGeografica(origem.getLatitude(), origem.getLongitude(), origem.getAltitude())
        .haversineDistance(new CoordenadaGeografica(destino.getLatitude(), destino.getLongitude(), destino.getAltitude()));
    LOGGER.debug("{}", distancia);
    return distancia;
  }

  public Double calcularDistanciaVincenty(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    Double distancia = new CoordenadaGeografica(origem.getLatitude(), origem.getLongitude(), origem.getAltitude())
        .vincentyDistance(new CoordenadaGeografica(destino.getLatitude(), destino.getLongitude(), destino.getAltitude()));
    LOGGER.debug("{}", distancia);
    return distancia;
  }

  /**
   * Calcula a distância espacial entre duas
   * coordenadas geográficas utilizando ECEF.
   *
   * @param origem coordenada de origem
   * @param destino coordenada de destino
   * @return distância em metros
   */
  public Double calcularDistanciaEspacial(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    
    double distancia = origem.distanciaEspacial(destino);

    LOGGER.debug("Distância espacial ECEF: {}", distancia);

    return distancia;
  }

  public Double calcularAzm(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    Double azm = new Azimute(origem, destino).getAzimuteMagnetico();
    LOGGER.debug("{}", azm);
    return azm;
  }

  public Double calcularAzv(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    Double azv = new Azimute(origem, destino).getAzimuteVerdadeiro();
    LOGGER.debug("{}", azv);
    return azv;
  }

  public String geomagnetismoInfo(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    return new Azimute(origem, destino).getGeomagnetismoInfo();
  }

}
