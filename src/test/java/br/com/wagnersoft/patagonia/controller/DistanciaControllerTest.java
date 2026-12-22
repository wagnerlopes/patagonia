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

  @BeforeEach
  void setup() {
    mockMvc = MockMvcBuilders
        .standaloneSetup(controller)
        .build();
  }

  @Test
  void deveObterDistanciaHaversine() throws Exception {

    // Arrange
    double lat1 = -23.5;
    double lon1 = -47.5;
    double alt1 = 1.0;
    double lat2 = -22.5;
    double lon2 = -46.5;
    double alt2 = 1.0;

    Double distancia = new CoordenadaGeografica(lat1, lon1, alt1).haversineDistance(new CoordenadaGeografica(lat2, lon2, alt2));

    when(geoSvc.calcularDistância1(lat1, lon1, alt1, lat2, lon2, alt2)).thenReturn(distancia);
    
    // Act
    MockHttpServletResponse response = mockMvc.perform(
        get("/distancias/haversine")
        .param("lat1", String.valueOf(lat1))
        .param("lon1", String.valueOf(lon1))
        .param("alt1", String.valueOf(alt1))
        .param("lat2", String.valueOf(lat2))
        .param("lon2", String.valueOf(lon2))
        .param("alt2", String.valueOf(alt2))
        )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse();

    // Converte JSON para DTO
    DistanciaDTO resultado = new ObjectMapper().readValue(response.getContentAsString(), DistanciaDTO.class);

    // Assert
    assertThat(resultado.distancia()).isEqualTo(distancia);
  }

  @Test
  void deveObterDistanciaVincenty() throws Exception {

    // Arrange
    double lat1 = -23.5;
    double lon1 = -47.5;
    double alt1 = 1.0;
    double lat2 = -22.5;
    double lon2 = -46.5;
    double alt2 = 1.0;

    Double distancia = new CoordenadaGeografica(lat1, lon1, alt1).vincentyDistance(new CoordenadaGeografica(lat2, lon2, alt2));

    when(geoSvc.calcularDistância2(lat1, lon1, alt1, lat2, lon2, alt2)).thenReturn(distancia);
    
    // Act
    MockHttpServletResponse response = mockMvc.perform(
        get("/distancias/vincenty")
        .param("lat1", String.valueOf(lat1))
        .param("lon1", String.valueOf(lon1))
        .param("alt1", String.valueOf(alt1))
        .param("lat2", String.valueOf(lat2))
        .param("lon2", String.valueOf(lon2))
        .param("alt2", String.valueOf(alt2))
        )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse();

    // Converte JSON para DTO
    DistanciaDTO resultado = new ObjectMapper().readValue(response.getContentAsString(), DistanciaDTO.class);

    // Assert
    assertThat(resultado.distancia()).isEqualTo(distancia);
  }

}
