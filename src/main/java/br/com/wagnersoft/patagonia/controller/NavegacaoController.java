package br.com.wagnersoft.patagonia.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.wagnersoft.patagonia.util.CoordenadaPolar;
import br.com.wagnersoft.patagonia.util.CoordenadaPolar.LatLonDTO;

/** 
 * NavegacaoController.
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
  public ResponseEntity<LatLonDTO> navegarAoDestino(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double azm, @RequestParam Double dist) {

    CoordenadaPolar coordenadaPolar = new CoordenadaPolar(lat1, lon1);

    LatLonDTO result = coordenadaPolar.pontoFinal(azm, dist);
    
    LOGGER.debug("{}", result);

    return ResponseEntity.ok(result);
  }
  
}
