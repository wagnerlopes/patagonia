package br.com.wagnersoft.patagonia.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.wagnersoft.patagonia.util.Azimute;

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

  @GetMapping("/verdadeiro")
  public ResponseEntity<Double> azimuteVerdadeiro(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double lat2, @RequestParam Double lon2) {

    Double result = new Azimute(lat1, lon1, lat2, lon2).getAzimuteVerdadeiro();

    LOGGER.debug("{}", result);

    return ResponseEntity.ok(result);
  }

  @GetMapping("/magnetico")
  public ResponseEntity<Double> azimuteMagnetico(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double lat2, @RequestParam Double lon2) {

    Double result = new Azimute(lat1, lon1, lat2, lon2).getAzimuteMagnetico();

    LOGGER.debug("{}", result);

    return ResponseEntity.ok(result);
  }

}
