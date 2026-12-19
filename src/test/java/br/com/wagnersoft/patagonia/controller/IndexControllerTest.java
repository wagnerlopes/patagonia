package br.com.wagnersoft.patagonia.controller;

import static org.mockito.ArgumentMatchers.anyLong;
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

import br.com.wagnersoft.patagonia.model.Municipio;
import br.com.wagnersoft.patagonia.service.IbgeService;
import br.com.wagnersoft.patagonia.service.MunicipioService;

@ExtendWith(MockitoExtension.class)
class IndexControllerTest {

  @Mock
  private MunicipioService munSvc;

  @Mock
  private IbgeService ibgeSvc;
  
  @InjectMocks
  private IndexController controller;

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
  void deveExibirPaginaIndex() throws Exception {

    // Arrange
    Map<Long, String> municipios = Map.of(
        3552205L, "Sorocaba",
        3550308L, "São Paulo"
        );

    when(munSvc.mapAll()).thenReturn(municipios);

    // Act / Assert
    mockMvc.perform(get("/"))
    .andExpect(status().isOk())
    .andExpect(view().name("index"))
    .andExpect(model().attribute("menu", "index"))
    .andExpect(model().attribute("allMunicipios", municipios));

    verify(munSvc).mapAll();
  }

  @Test
  void deveExibirPaginaAbout() throws Exception {
    mockMvc.perform(get("/about"))
    .andExpect(status().isOk())
    .andExpect(view().name("about"));
  }

  @Test
  void deveExibirPaginaIndexComMunicipio() throws Exception {
    Municipio m = new Municipio();
    m.setId(1L);
    m.setNome("X");

    Long pop = 1L;
    Double pib = 1.0;
    
    when(munSvc.findById(1L)).thenReturn(m);
    when(ibgeSvc.obterPopulacao(1L)).thenReturn(pop);
    when(ibgeSvc.obterPib(1L)).thenReturn(pib);

    mockMvc.perform(get("/municipio").param("id", String.valueOf(1L)))
    .andExpect(status().isOk())
    .andExpect(model().attribute("municipio", m))
    .andExpect(model().attribute("populacao", pop))
    .andExpect(model().attribute("pib", pib * 1000.0))
    .andExpect(view().name("index"));
    
    verify(munSvc).findById(anyLong());
    verify(ibgeSvc).obterPopulacao(anyLong());
    verify(ibgeSvc).obterPib(anyLong());
    
  }
  
}
