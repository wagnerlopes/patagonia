package br.com.wagnersoft.patagonia.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.com.wagnersoft.patagonia.util.Azimute;

public class AzimuteControllerTest {

  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    mockMvc = MockMvcBuilders
        .standaloneSetup(new AzimuteController())
        .build();
  }

  @Test
  void deveObterAzimuteVerdadeiro() throws Exception {

    // Arrange
    double lat1 = -23.5;
    double lon1 = -47.5;
    double lat2 = -22.5;
    double lon2 = -46.5;

    Double esperado = new Azimute(lat1, lon1, lat2, lon2).getAzimuteVerdadeiro();

    // Act
    String response = mockMvc.perform(
        get("/azimutes/verdadeiro")
        .param("lat1", String.valueOf(lat1))
        .param("lon1", String.valueOf(lon1))
        .param("lat2", String.valueOf(lat2))
        .param("lon2", String.valueOf(lon2))
        )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    // Assert
    assertThat(Double.parseDouble(response)).isEqualTo(esperado);
  }

  @Test
  void deveObterAzimuteMagnetico() throws Exception {

    // Arrange
    double lat1 = -23.5;
    double lon1 = -47.5;
    double lat2 = -22.5;
    double lon2 = -46.5;

    Double esperado = new Azimute(lat1, lon1, lat2, lon2).getAzimuteMagnetico();

    // Act
    String response = mockMvc.perform(
        get("/azimutes/magnetico")
        .param("lat1", String.valueOf(lat1))
        .param("lon1", String.valueOf(lon1))
        .param("lat2", String.valueOf(lat2))
        .param("lon2", String.valueOf(lon2))
        )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    // Assert
    assertThat(Double.parseDouble(response)).isEqualTo(esperado);
  }

  @Test
  void deveRetornarBadRequestQuandoParametroAusente() throws Exception {

    mockMvc.perform(
        get("/azimutes/verdadeiro")
        .param("lat1", "-23.5")
        .param("lon1", "-47.5")
        .param("lat2", "-22.5")
        )
    .andExpect(status().isBadRequest());
  }

  @Test
  void deveRetornarBadRequestQuandoParametroInvalido() throws Exception {

    mockMvc.perform(
        get("/azimutes/verdadeiro")
        .param("lat1", "invalido")
        .param("lon1", "-47.5")
        .param("lat2", "-22.5")
        .param("lon2", "-46.5")
        )
    .andExpect(status().isBadRequest());
  }

}
