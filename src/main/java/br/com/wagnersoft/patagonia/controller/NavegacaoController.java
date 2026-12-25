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
import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;

/** 
 * Controller Spring MVC responsável por gerenciar as requisições relacionadas a navegação da origem ao destino.
 * <p>
 * Centraliza os endpoints referentes a navegação através do caminho base {@code /navegacao}.
 * </p>
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@RestController
@RequestMapping(value = "/navegacao", produces = MediaType.APPLICATION_JSON_VALUE)
public class NavegacaoController {

  protected static final Logger LOGGER = LoggerFactory.getLogger(NavegacaoController.class);

  @GetMapping
  public ResponseEntity<CoordenadaGeografica> navegarAoDestino(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double azm, @RequestParam Double dist) {

    CoordenadaGeografica coor = new CoordenadaGeografica(lat1, lon1, "Origem");

    double azv = Azimute.magneticToTrue(azm, new Azimute(coor, coor).getDeclinacaoMagnetica());
    
    CoordenadaGeografica result = coor.calcularDestino(azv, dist * 1000.0);

    LOGGER.debug("{}", result);

    return ResponseEntity.ok(result);
  }

}
