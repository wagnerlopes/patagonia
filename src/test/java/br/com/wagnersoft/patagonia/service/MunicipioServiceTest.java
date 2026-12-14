package br.com.wagnersoft.patagonia.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.wagnersoft.patagonia.config.AppProperties;
import br.com.wagnersoft.patagonia.model.Municipio;

public class MunicipioServiceTest {

  private AppProperties props;
  
  private MunicipioService svc;
  
  private static final String JUNDIAI = "Jundiaí";

  private static final Long IBGE_ID = 3525904L;

  @BeforeEach
  void setup() {
    props = new AppProperties();
    props.setMunicipiosFile("municipios.json");
    svc = new MunicipioService(props);
  }

  @Test
  void arquivoMunicipiosIncorreto() {
    AppProperties props = new AppProperties();
    props.setMunicipiosFile("WMM.COF"); // arquivo com formato inválido
    assertThrows(Throwable.class, () -> new MunicipioService(props));
  }
  
  @Test
  void devePesquisarPorId() {
    Municipio mun = svc.findById(IBGE_ID);
    assertThat(mun.getId()).isEqualTo(IBGE_ID);
  }

  @Test
  void devePesquisarPorNome() {
    Optional<Municipio> mun = svc.findByNome(JUNDIAI);
    assertThat(mun.isPresent()).isTrue();
    assertThat(mun.get().getNome()).isEqualTo(JUNDIAI);
  }

  @Test
  void listarTodosMunicipios() {
    List<Municipio> listAll = svc.listAll();
    Map<Long, String> mapAll = svc.mapAll();
    assertThat(listAll).isNotEmpty();
    assertThat(mapAll).isNotEmpty();
  }
  
}
