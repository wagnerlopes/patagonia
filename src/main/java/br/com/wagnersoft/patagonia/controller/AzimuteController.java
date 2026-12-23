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
 * AzimuteController.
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
  public ResponseEntity<Double> azimuteVerdadeiro(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double lat2, @RequestParam Double lon2) {
    CoordenadaGeografica origem = new CoordenadaGeografica(lat1, lon1);
    CoordenadaGeografica destino = new CoordenadaGeografica(lat2, lon2);
    Double azv = this.geoSvc.calcularAzv(origem, destino);
    return ResponseEntity.ok(azv);
  }

  @GetMapping("/magnetico")
  public ResponseEntity<Double> azimuteMagnetico(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double lat2, @RequestParam Double lon2) {
    CoordenadaGeografica origem = new CoordenadaGeografica(lat1, lon1);
    CoordenadaGeografica destino = new CoordenadaGeografica(lat2, lon2);
    Double azm = this.geoSvc.calcularAzm(origem, destino);
    return ResponseEntity.ok(azm);
  }

}
