package br.com.wagnersoft.patagonia.geomagnetismo;

import java.time.LocalDate;

import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;

/**
 * Contrato da interface do modelo geomagnético.
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
public interface ModeloGeomagnetico {

  double obterDeclinacaoMagnetica(CoordenadaGeografica coordenada);

  double obterDeclinacaoMagnetica(CoordenadaGeografica coordenada, LocalDate data);

  String obterInformacoesGeomagneticas(CoordenadaGeografica coordenada);

}
