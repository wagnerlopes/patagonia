package br.com.wagnersoft.patagonia.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.com.wagnersoft.patagonia.util.CoordenadaPolar;
import br.com.wagnersoft.patagonia.util.CoordenadaPolar.LatLonDTO;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class NavegacaoControllerTest {

  private MockMvc mockMvc;

  @BeforeEach
  void setup() {

    mockMvc = MockMvcBuilders
        .standaloneSetup(new NavegacaoController())
        .build();
  }

  @Test
  void deveExibirRetornarPontoFinal() throws Exception {
    // Arrange
    double lat1 = -23.5;
    double lon1 = -47.5;
    double azm = 45.0;
    double dist = 1.0;

    LatLonDTO esperado = new CoordenadaPolar(lat1, lon1).pontoFinal(azm, dist);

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

    LatLonDTO resultado = new ObjectMapper().readValue(response, LatLonDTO.class);

    // Assert
    assertThat(resultado).isEqualTo(esperado);

  }

}
