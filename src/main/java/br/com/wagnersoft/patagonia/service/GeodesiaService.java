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

  /**
   * Calcula a distância entre duas coordenadas geográficas utilizando algoritmo de Haversine.
   *
   * @param origem coordenada geográfica da origem
   * @param destino coordenada geográfica do destino
   * @return distância em metros
   */
  public Double calcularDistanciaHaversine(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    Double distancia = origem.calcularDistanciaHaversine(destino);
    LOGGER.debug("Distância Haversine: {}", distancia);
    return distancia;
  }

  /**
   * Calcula a distância entre duas coordenadas geográficas utilizando algoritmo de Vincenty.
   *
   * @param origem coordenada geográfica da origem
   * @param destino coordenadageográfica do destino
   * @return distância em metros
   */
  public Double calcularDistanciaVincenty(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    Double distancia = origem.calcularDistanciaVincenty(destino);
    LOGGER.debug("Distância Vincenty: {}", distancia);
    return distancia;
  }

  /**
   * Calcula a distância espacial entre duas coordenadas geográficas utilizando ECEF.
   *
   * @param origem coordenada de origem
   * @param destino coordenada de destino
   * @return distância em metros
   */
  public Double calcularDistanciaEspacial(CoordenadaGeografica origem, CoordenadaGeografica destino) {

    double distancia = origem.calcularDistanciaEspacial(destino);

    LOGGER.debug("Distância espacial ECEF: {}", distancia);

    return distancia;
  }

  /**
   * Calcula o azimute magnético entre duas coordenadas geográficas.
   *
   * @param origem coordenada de origem
   * @param destino coordenada de destino
   * @return azimute em graus decimais
   */
  public Double calcularAzimuteMagnetico(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    Double azm = new Azimute(origem, destino).calcularAzimuteMagnetico();
    LOGGER.debug("{}", azm);
    return azm;
  }

  /**
   * Calcula o azimute verdadeiro entre duas coordenadas geográficas.
   *
   * @param origem coordenada de origem
   * @param destino coordenada de destino
   * @return azimute em graus decimais
   */
  public Double calcularAzimuteVerdadeiro(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    Double azv = new Azimute(origem, destino).calcularAzimuteVerdadeiro();
    LOGGER.debug("{}", azv);
    return azv;
  }

  /**
   * Calcula o azimute verdadeiro entre duas coordenadas geográficas.
   *
   * @param origem coordenada de origem
   * @param destino coordenada de destino
   * @return azimute em graus decimais
   */
  public CoordenadaGeografica calcularDestino(CoordenadaGeografica origem, Double azm, Double distancia) {
    
    double dm = new Azimute(origem, origem).obterDeclinacaoMagnetica();
    
    double azv = Azimute.converterMagneticoParaVerdadeiro(azm, dm);
    
    CoordenadaGeografica destino = origem.calcularDestino(azv, distancia * 1000.0);

    LOGGER.debug("{}", destino);
    
    return destino;
  }
  
  /**
   * Consulta as informações de geomagnetismo da coordenada de origem.
   *
   * @param origem coordenada de origem
   * @return azimute em graus decimais
   */
  public String obterInformacoesGeomagneticas(CoordenadaGeografica origem) {
    return new Azimute(origem, origem).obterGeomagnetismo();
  }

}
