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
 * relacionadas à navegação da origem ao destino.
 * <p>
 * Centraliza os endpoints referentes à navegação através
 * do caminho base {@code /navegacao}.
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

  @Autowired
  private GeodesiaService geoSvc;

  @GetMapping
  public ResponseEntity<CoordenadaGeografica> obterDestino(
      @RequestParam("lat1") Double lat1,
      @RequestParam("lon1") Double lon1,
      @RequestParam("azm")  Double azm,
      @RequestParam("dist") Double dist) {

    CoordenadaGeografica coor = new CoordenadaGeografica(lat1, lon1, "Origem");

    CoordenadaGeografica result = this.geoSvc.calcularDestino(coor, azm, dist);

    return ResponseEntity.ok(result);
  }
}
