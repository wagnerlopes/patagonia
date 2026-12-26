package br.com.wagnersoft.patagonia.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.com.wagnersoft.patagonia.controller.DistanciaController.DistanciaDTO;
import br.com.wagnersoft.patagonia.service.GeodesiaService;
import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class DistanciaControllerTest {

  @Mock
  private GeodesiaService geoSvc;
  
  @InjectMocks
  private DistanciaController controller;

  private MockMvc mockMvc;

  private CoordenadaGeografica origem;

  private CoordenadaGeografica destino;

  @BeforeEach
  void setup() {
    origem = new CoordenadaGeografica(-23.5, -47.5, "Origem");
    destino = new CoordenadaGeografica(-23.4, -46.5, "Destino");

    mockMvc = MockMvcBuilders
        .standaloneSetup(controller)
        .build();
  }

  @Test
  void deveObterDistanciaHaversine() throws Exception {

    // Arrange
    Double distancia = origem.calcularDistanciaHaversine(destino);

    when(geoSvc.calcularDistanciaHaversine(origem, destino)).thenReturn(distancia);
    
    // Act
    MockHttpServletResponse response = mockMvc.perform(
        get("/distancias/haversine")
        .param("lat1", String.valueOf(origem.getLatitude()))
        .param("lon1", String.valueOf(origem.getLongitude()))
        .param("alt1", String.valueOf(0.0))
        .param("lat2", String.valueOf(destino.getLatitude()))
        .param("lon2", String.valueOf(destino.getLongitude()))
        .param("alt2", String.valueOf(0.0))
        )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse();

    // Converte JSON para DTO
    DistanciaDTO resultado = new ObjectMapper().readValue(response.getContentAsString(), DistanciaDTO.class);

    // Assert
    assertThat(resultado.distanciaKm()).isEqualTo(distancia / 1000.0);
  }

  @Test
  void deveObterDistanciaVincenty() throws Exception {

    // Arrange
    Double distancia = origem.calcularDistanciaVincenty(destino);

    when(geoSvc.calcularDistanciaVincenty(origem, destino)).thenReturn(distancia);
    
    // Act
    MockHttpServletResponse response = mockMvc.perform(
        get("/distancias/vincenty")
        .param("lat1", String.valueOf(origem.getLatitude()))
        .param("lon1", String.valueOf(origem.getLongitude()))
        .param("alt1", String.valueOf(0.0))
        .param("lat2", String.valueOf(destino.getLatitude()))
        .param("lon2", String.valueOf(destino.getLongitude()))
        .param("alt2", String.valueOf(0.0))
        )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse();

    // Converte JSON para DTO
    DistanciaDTO resultado = new ObjectMapper().readValue(response.getContentAsString(), DistanciaDTO.class);

    // Assert
    assertThat(resultado.distanciaKm()).isEqualTo(distancia / 1000.0);
  }

}
