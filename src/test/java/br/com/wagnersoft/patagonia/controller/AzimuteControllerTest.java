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
import br.com.wagnersoft.patagonia.util.Azimute;
import br.com.wagnersoft.patagonia.util.CoordenadaGeografica;

@ExtendWith(MockitoExtension.class)
class AzimuteControllerTest {

  @Mock
  private GeodesiaService geoSvc;
  
  @InjectMocks
  private AzimuteController controller;
  
  private MockMvc mockMvc;

  private CoordenadaGeografica origem;

  private CoordenadaGeografica destino;
  
  @BeforeEach
  void setup() {
    origem = new CoordenadaGeografica(-23.166864, -47.061320, "Origem");
    destino = new CoordenadaGeografica(-23.2310352, -46.9986411, "Destino");

    mockMvc = MockMvcBuilders
        .standaloneSetup(controller)
        .build();
  }

  @Test
  void deveObterAzimuteVerdadeiro() throws Exception {

    // Arrange
    Double esperado = new Azimute(origem, destino).calcularAzimuteVerdadeiro();

    when(geoSvc.calcularAzimuteVerdadeiro(origem, destino)).thenReturn(esperado);
    
    // Act
    String response = mockMvc.perform(
        get("/azimutes/verdadeiro")
        .param("lat1", String.valueOf(origem.getLatitude()))
        .param("lon1", String.valueOf(origem.getLongitude()))
        .param("lat2", String.valueOf(destino.getLatitude()))
        .param("lon2", String.valueOf(destino.getLongitude()))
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
    Double esperado = new Azimute(origem, destino).calcularAzimuteMagnetico();

    when(geoSvc.calcularAzimuteMagnetico(origem, destino)).thenReturn(esperado);
    
    // Act
    String response = mockMvc.perform(
        get("/azimutes/magnetico")
        .param("lat1", String.valueOf(origem.getLatitude()))
        .param("lon1", String.valueOf(origem.getLongitude()))
        .param("lat2", String.valueOf(destino.getLatitude()))
        .param("lon2", String.valueOf(destino.getLongitude()))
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
