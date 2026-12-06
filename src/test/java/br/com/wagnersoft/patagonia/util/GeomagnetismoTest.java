package br.com.wagnersoft.patagonia.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

public class GeomagnetismoTest {

  @Test
  void deveIniciarSemCalculos() {
    Geomagnetismo geomagnetismo = new Geomagnetismo();
    System.out.print(geomagnetismo.getWMMInfo());
    assertEquals("WMM-2025     11/13/2024", geomagnetismo.getWMMInfo());
  }

  @Test
  void deveCalcularComLatLon() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0);
    assertEquals(-3.778514678992018, geomagnetismo.getDeclination());
  }

  @Test
  void deveCalcularComLatLonAlt() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0, 0.0);
    assertEquals(-3.778514678992018, geomagnetismo.getDeclination());
  }

  @Test
  void deveCalcularComLatLonAltDate() {
    Geomagnetismo geomagnetismo = new Geomagnetismo(0.0, 0.0, 0.0, LocalDate.now());
    System.out.print(geomagnetismo.toString());
    assertEquals(-3.778514678992018, geomagnetismo.getDeclination());
  }
  
}
