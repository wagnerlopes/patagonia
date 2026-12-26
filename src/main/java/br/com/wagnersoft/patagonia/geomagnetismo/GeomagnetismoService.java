package br.com.wagnersoft.patagonia.geomagnetismo;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;

@Service
public class GeomagnetismoService implements ModeloGeomagnetico {

  @Override
  public double obterDeclinacaoMagnetica(CoordenadaGeografica coordenada) {

    Geomagnetismo gm = new Geomagnetismo(coordenada.getLatitude(), coordenada.getLongitude());

    return gm.getDeclination();
  }

  @Override
  public double obterDeclinacaoMagnetica(CoordenadaGeografica coordenada, LocalDate data) {

    Geomagnetismo gm = new Geomagnetismo(coordenada.getLatitude(), coordenada.getLongitude(), coordenada.getAltitude(), data);

    return gm.getDeclination();
  }
  
  @Override
  public String obterInformacoesGeomagneticas(CoordenadaGeografica coordenada) {

    Geomagnetismo gm = new Geomagnetismo(coordenada.getLatitude(), coordenada.getLongitude());

    return gm.toString();
  }

}
