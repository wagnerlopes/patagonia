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
 * Controller Spring MVC responsável por gerenciar as requisições relacionadas ao cálculo de <strong>azimutes</strong>.
 * <p>
 * Centraliza os endpoints referentes ao cáculo de azimutes através do caminho base {@code /azimutes}.
 * </p>
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@RestController
@RequestMapping(value = "/azimutes", produces = MediaType.APPLICATION_JSON_VALUE)
public class AzimuteController {

  protected static final Logger LOGGER = LoggerFactory.getLogger(AzimuteController.class);

  @Autowired
  private GeodesiaService geoSvc;

  @GetMapping("/verdadeiro")
  public ResponseEntity<Double> obterAzimuteVerdadeiro(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double lat2, @RequestParam Double lon2) {

    CoordenadaGeografica origem = new CoordenadaGeografica(lat1, lon1, "Origem");
    CoordenadaGeografica destino = new CoordenadaGeografica(lat2, lon2, "Destino");

    double azv = this.geoSvc.calcularAzimuteVerdadeiro(origem, destino);

    LOGGER.debug("AZV = {}", azv);

    return ResponseEntity.ok(azv);
  }

  @GetMapping("/magnetico")
  public ResponseEntity<Double> obterAzimuteMagnetico(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double lat2, @RequestParam Double lon2) {

    CoordenadaGeografica origem = new CoordenadaGeografica(lat1, lon1, "Origem");
    CoordenadaGeografica destino = new CoordenadaGeografica(lat2, lon2, "Destino");

    double azm = this.geoSvc.calcularAzimuteMagnetico(origem, destino);

    LOGGER.debug("AZM = {}", azm);

    return ResponseEntity.ok(azm);
  }

}
