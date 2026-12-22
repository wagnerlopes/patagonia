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

/** 
 * DistanciaController.
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@RestController
@RequestMapping(value = "/distancias", produces = MediaType.APPLICATION_JSON_VALUE)
public class DistanciaController {

	protected static final Logger LOGGER = LoggerFactory.getLogger(DistanciaController.class);

  public record DistanciaDTO(Double distancia, Double azv, Double azm, String gm) { };

  @Autowired
  private GeodesiaService geoSvc;
  
  @GetMapping("/haversine")
  public ResponseEntity<DistanciaDTO> distanciaHaversine(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double alt1, @RequestParam Double lat2, @RequestParam Double lon2, @RequestParam Double alt2) {
    DistanciaDTO result = this.calcInfo(lat1, lon1, alt1, lat2, lon2, alt2, true);
    return ResponseEntity.ok(result);
  }
  
	@GetMapping("/vincenty")
	public ResponseEntity<DistanciaDTO> distanciaVincenty(@RequestParam Double lat1, @RequestParam Double lon1, @RequestParam Double alt1, @RequestParam Double lat2, @RequestParam Double lon2, @RequestParam Double alt2) {
    DistanciaDTO result = this.calcInfo(lat1, lon1, alt1, lat2, lon2, alt2, false);
		return ResponseEntity.ok(result);
	}

	private DistanciaDTO calcInfo(Double lat1, Double lon1, Double alt1, Double lat2, Double lon2, Double alt2, boolean haversine) {
    LOGGER.debug("Lat1: {} Lon1: {} Lat2: {} Lon2: {}", lat1, lon1, lat2, lon2);
    Double distancia = haversine ? this.geoSvc.calcularDistância1(lat1, lon1, alt1, lat2, lon2, alt2) :
                                   this.geoSvc.calcularDistância2(lat1, lon1, alt1, lat2, lon2, alt2);
    Double azv = this.geoSvc.calcularAzv(lat1, lon1, lat2, lon2);
    Double azm = this.geoSvc.calcularAzm(lat1, lon1, lat2, lon2);
    String gmInfo = this.geoSvc.geomagnetismoInfo(lat1, lon1, lat2, lon2);
    DistanciaDTO dto = new DistanciaDTO(distancia, azv, azm, gmInfo);
    LOGGER.debug("{}", dto);
	  return dto;
	}

}
