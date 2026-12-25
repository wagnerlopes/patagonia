package br.com.wagnersoft.patagonia.service;

import static java.util.Objects.requireNonNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.com.wagnersoft.patagonia.geomagnetismo.ModeloGeomagnetico;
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

  private final ModeloGeomagnetico modeloGeomagnetico;

  public GeodesiaService(ModeloGeomagnetico modeloGeomagnetico) {
    this.modeloGeomagnetico = requireNonNull(modeloGeomagnetico, "Modelo geomagnético obrigatório");
  }

  /**
   * Calcula a distância entre duas coordenadas geográficas utilizando algoritmo de Haversine.
   *
   * @param origem coordenada geográfica da origem
   * @param destino coordenada geográfica do destino
   * @return distância em metros
   */
  public double calcularDistanciaHaversine(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    double distancia = origem.calcularDistanciaHaversine(destino);

    LOGGER.debug("Distância Haversine: {} m", distancia);

    return distancia;
  }

  /**
   * Calcula a distância entre duas coordenadas geográficas utilizando algoritmo de Vincenty.
   *
   * @param origem coordenada geográfica da origem
   * @param destino coordenadageográfica do destino
   * @return distância em metros
   */
  public double calcularDistanciaVincenty(CoordenadaGeografica origem, CoordenadaGeografica destino) {
    
    double distancia = origem.calcularDistanciaVincenty(destino);

    LOGGER.debug("Distância Vincenty: {} m", distancia);

    return distancia;
  }

  /**
   * Calcula a distância espacial entre duas coordenadas geográficas utilizando ECEF.
   *
   * @param origem coordenada de origem
   * @param destino coordenada de destino
   * @return distância em metros
   */
  public double calcularDistanciaEspacial(CoordenadaGeografica origem, CoordenadaGeografica destino) {

    double distancia = origem.calcularDistanciaEspacial(destino);

    LOGGER.debug("Distância espacial ECEF: {} m", distancia);

    return distancia;
  }

  /**
   * Calcula o azimute magnético entre duas coordenadas geográficas.
   *
   * @param origem coordenada de origem
   * @param destino coordenada de destino
   * @return azimute em graus decimais
   */
  public double calcularAzimuteMagnetico(CoordenadaGeografica origem, CoordenadaGeografica destino) {

    double azv = new Azimute(origem, destino).calcularAzimuteVerdadeiro();

    double declinacao = modeloGeomagnetico.obterDeclinacaoMagnetica(origem);

    double azm = Azimute.converterVerdadeiroParaMagnetico(azv, declinacao);

    LOGGER.debug("AZM: {}°", azm);

    return azm;
  }

  /**
   * Calcula o azimute verdadeiro entre duas coordenadas geográficas.
   *
   * @param origem coordenada de origem
   * @param destino coordenada de destino
   * @return azimute em graus decimais
   */
  public double calcularAzimuteVerdadeiro(CoordenadaGeografica origem, CoordenadaGeografica destino) {

    double azv = new Azimute(origem, destino).calcularAzimuteVerdadeiro();

    LOGGER.debug("AZV: {}°", azv);

    return azv;
  }

  /**
   * Calcula o azimute verdadeiro entre duas coordenadas geográficas.
   *
   * @param origem coordenada de origem
   * @param azimuteVerdadeiro azimute verdadeiro em graus
   * @param distanciaMetros distância em metros
   * @return coordenadas geográficas do destino
   */
  public CoordenadaGeografica calcularDestino(CoordenadaGeografica origem, double azimuteVerdadeiro, double distanciaMetros) {

    requireNonNull(origem, "Origem obrigatória");

    validarDistancia(distanciaMetros);

    double dm = modeloGeomagnetico.obterDeclinacaoMagnetica(origem);

    double azv = Azimute.converterMagneticoParaVerdadeiro(azimuteVerdadeiro, dm);

    CoordenadaGeografica destino = origem.calcularDestino(azv, distanciaMetros);

    LOGGER.debug("Destino: {}", destino);

    return destino;
  }

  /**
   * Consulta as informações de geomagnetismo da coordenada de origem.
   *
   * @param origem coordenada de origem
   * @return informações geomagnéticas
   */
  public String obterInformacoesGeomagneticas(CoordenadaGeografica origem) {
    return modeloGeomagnetico.obterInformacoesGeomagneticas(origem);
  }

  /**
   * Valida a distância informada.
   */
  private static void validarDistancia(double distanciaMetros) {

    if (!Double.isFinite(distanciaMetros) || distanciaMetros < 0.0) {
      throw new IllegalArgumentException("Distância inválida: " + distanciaMetros);
    }

  }  

}
