package br.com.wagnersoft.patagonia.geomagnetismo;

import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;

public interface ModeloGeomagnetico {

  double obterDeclinacaoMagnetica(CoordenadaGeografica coordenada);

  String obterInformacoesGeomagneticas(CoordenadaGeografica coordenada);

}
