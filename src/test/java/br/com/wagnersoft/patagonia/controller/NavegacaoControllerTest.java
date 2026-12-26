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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.com.wagnersoft.patagonia.service.GeodesiaService;
import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class NavegacaoControllerTest {

  @Mock
  private GeodesiaService geoSvc;
  
  @InjectMocks
  private NavegacaoController controller;

  private MockMvc mockMvc;

  @BeforeEach
  void setup() {

    mockMvc = MockMvcBuilders
        .standaloneSetup(controller)
        .build();
  }

  @Test
  void deveCalcularDestino() throws Exception {

    // Arrange
    double lat1 = -23.5;
    double lon1 = -47.5;
    double azm = 45.0;
    double dist = 1.0;

    CoordenadaGeografica origem = new CoordenadaGeografica(lat1, lon1, "Origem");

    CoordenadaGeografica destino = origem.calcularDestino(azm, dist);
    
    when(geoSvc.calcularDestino(origem, azm, dist)).thenReturn(destino);

    // Act
    String response = mockMvc.perform(
        get("/navegacao")
        .param("lat1", String.valueOf(lat1))
        .param("lon1", String.valueOf(lon1))
        .param("azm", String.valueOf(azm))
        .param("dist", String.valueOf(dist))
        )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    CoordenadaGeografica resultado = new ObjectMapper().readValue(response, CoordenadaGeografica.class);

    // Assert
    assertThat(resultado).isEqualTo(destino);
  }

}
