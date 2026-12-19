package br.com.wagnersoft.patagonia.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.View;

import br.com.wagnersoft.patagonia.service.MunicipioService;

@ExtendWith(MockitoExtension.class)
class GeodesiaControllerTest {

  @Mock
  private MunicipioService munSvc;

  @InjectMocks
  private GeodesiaController controller;

  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    
    View view = mock(View.class);
    
    mockMvc = MockMvcBuilders
        .standaloneSetup(controller)
        .setSingleView(view)
        .build();
  }

  @Test
  void deveExibirPaginaGeodesia() throws Exception {

    // Arrange
    Map<Long, String> municipios = Map.of(
        3552205L, "Sorocaba",
        3550308L, "São Paulo"
        );

    when(munSvc.mapAll()).thenReturn(municipios);

    // Act / Assert
    mockMvc.perform(get("/geodesia"))
    .andExpect(status().isOk())
    .andExpect(view().name("geodesia"))
    .andExpect(model().attribute("menu", "geodesia"))
    .andExpect(model().attribute("allMunicipios", municipios));

    verify(munSvc).mapAll();
  }

}
