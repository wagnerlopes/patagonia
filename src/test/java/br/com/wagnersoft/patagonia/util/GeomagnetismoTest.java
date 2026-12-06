package br.com.wagnersoft.patagonia.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

public class GeomagnetismoTest {

  private static final Double EXPECTED = -3.7781759347645756;
  
  @Test
  void deveIniciarSemCalculos() {
    Geomagnetismo geomagnetismo = new Geomagnetismo();
    System.out.println(geomagnetismo.getWMMInfo());
    assertEquals("WMM-2025     11/13/2024", geomagnetismo.getWMMInfo());
  }

  @Test
  void deveCalcularComLatLon() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0);
    assertEquals(EXPECTED, geomagnetismo.getDeclination());
  }

  @Test
  void deveCalcularComLatLonAlt() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0, 0.0);
    assertEquals(EXPECTED, geomagnetismo.getDeclination());
  }

  @Test
  void deveCalcularComLatLonAltDate() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0, 0.0, LocalDate.now());
    System.out.println(geomagnetismo.toString());
    assertEquals(EXPECTED, geomagnetismo.getDeclination());
  }
  
}
