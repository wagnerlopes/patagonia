package br.com.wagnersoft.patagonia.geomagnetismo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

public class GeomagnetismoTest {

  private static final Double EXPECTED = -3.8;
  
  @Test
  void deveIniciarSemCalculos() {
    Geomagnetismo geomagnetismo = new Geomagnetismo();
    System.out.println(geomagnetismo.getWMMInfo());
    assertEquals("WMM-2025     11/13/2024", geomagnetismo.getWMMInfo());
  }

  @Test
  void deveCalcularComLatLon() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0);
    assertEquals(EXPECTED, Math.round(geomagnetismo.getDeclination() * 10.0) / 10.0);
  }

  @Test
  void deveCalcularComLatLonAlt() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0, 0.0);
    assertEquals(EXPECTED, Math.round(geomagnetismo.getDeclination() * 10.0) / 10.0);
  }

  @Test
  void deveCalcularComLatLonAltDate() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0, 0.0, LocalDate.now());
    System.out.println(geomagnetismo.toString());
    assertEquals(EXPECTED, Math.round(geomagnetismo.getDeclination() * 10.0) / 10.0);
  }

  @Test
  void deveCalcularComLatLonPoloNorte() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(90.0, 0.0);
    assertEquals(18.2, Math.round(geomagnetismo.getDeclination() * 10.0) / 10.0);
  }
  
}
