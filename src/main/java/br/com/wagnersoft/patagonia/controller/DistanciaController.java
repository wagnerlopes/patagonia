package br.com.wagnersoft.patagonia.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.wagnersoft.patagonia.service.GeodesiaService;
import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;

/**
 * Controller Spring MVC responsável por gerenciar as requisições
 * relacionadas ao cálculo de distâncias.
 *
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@RestController
@RequestMapping(value = "/distancias", produces = MediaType.APPLICATION_JSON_VALUE)
public class DistanciaController {

  protected static final Logger LOGGER = LoggerFactory.getLogger(DistanciaController.class);

  public record DistanciaDTO(Double distanciaKm, Double azv, Double azm, String gm) {
  }

  @Autowired
  private GeodesiaService geoSvc;

  @GetMapping("/haversine")
  public ResponseEntity<DistanciaDTO> distanciaHaversine(
      @RequestParam("lat1") Double lat1,
      @RequestParam("lon1") Double lon1,
      @RequestParam("alt1") Double alt1,
      @RequestParam("lat2") Double lat2,
      @RequestParam("lon2") Double lon2,
      @RequestParam("alt2") Double alt2) {

    CoordenadaGeografica origem = new CoordenadaGeografica(lat1, lon1, "Origem");

    CoordenadaGeografica destino = new CoordenadaGeografica(lat2, lon2, "Destino");

    DistanciaDTO result = this.calcularAzimutesDistancias(origem, destino, true);

    LOGGER.debug("DTO = {}", result);

    return ResponseEntity.ok(result);
  }

  @GetMapping("/vincenty")
  public ResponseEntity<DistanciaDTO> distanciaVincenty(
      @RequestParam("lat1") Double lat1,
      @RequestParam("lon1") Double lon1,
      @RequestParam("alt1") Double alt1,
      @RequestParam("lat2") Double lat2,
      @RequestParam("lon2") Double lon2,
      @RequestParam("alt2") Double alt2) {

    CoordenadaGeografica origem = new CoordenadaGeografica(lat1, lon1, "Origem");

    CoordenadaGeografica destino = new CoordenadaGeografica(lat2, lon2, "Destino");

    DistanciaDTO result = this.calcularAzimutesDistancias(origem, destino, false);

    LOGGER.debug("DTO = {}", result);

    return ResponseEntity.ok(result);
  }

  private DistanciaDTO calcularAzimutesDistancias(
      CoordenadaGeografica origem,
      CoordenadaGeografica destino,
      boolean haversine) {

    double distancia = haversine ? this.geoSvc.calcularDistanciaHaversine(origem, destino)
        : this.geoSvc.calcularDistanciaVincenty(origem, destino);

    double azv = this.geoSvc.calcularAzimuteVerdadeiro(origem, destino);
    double azm = this.geoSvc.calcularAzimuteMagnetico(origem, destino);

    String gmInfo = this.geoSvc.obterInformacoesGeomagneticas(origem);

    DistanciaDTO result = new DistanciaDTO(distancia / 1000.0, azv, azm, gmInfo);

    LOGGER.debug("{}", result);

    LOGGER.debug("Haversine = {}", this.geoSvc.calcularDistanciaHaversine(origem, destino));

    LOGGER.debug("Vincenty = {}", this.geoSvc.calcularDistanciaVincenty(origem, destino));

    return result;
  }
}
