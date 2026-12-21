package br.com.wagnersoft.patagonia.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.com.wagnersoft.patagonia.controller.AzimuteController;
import br.com.wagnersoft.patagonia.util.Azimute;
import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;
import br.com.wagnersoft.patagonia.util.CoordenadaPolar;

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
  
  private Azimute azimuteUtil;
  
  private CoordenadaPolar polaresUtil;
  
  private CoordenadaGeografica coordUtil;
  
  public void calcularDistância() {
    
  }

  public Double calcularAzm(Double lat1, Double lon1, Double lat2, Double lon2) {
    Double azm = azimuteUtil.getAzimuteMagnetico();
    LOGGER.debug("{}", azm);
    return azm;
  }

  public Double calcularAzv(Double lat1, Double lon1, Double lat2, Double lon2) {
    Double azv = azimuteUtil.getAzimuteVerdadeiro();
    LOGGER.debug("{}", azv);
    return azv;
  }
  
}
