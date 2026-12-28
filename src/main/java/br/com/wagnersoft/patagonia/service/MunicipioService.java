package br.com.wagnersoft.patagonia.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import br.com.wagnersoft.patagonia.config.AppProperties;
import br.com.wagnersoft.patagonia.model.Municipio;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/** 
 * Serviço responsável pelo gerenciamento e pelas regras de negócio da entidade {@link Municipio}.
 * 
 * <p>Utiliza o arquivo municipio.json baixado da APi do IBGE contento informações de todos os
 * municípios brasileiros.</p>
 * 
 * <p>Mantém um cache das informações carregadas do arquivo opara utilização dentro do aplicativo.</p>
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Service
public class MunicipioService {

  private static final Logger LOGGER = LoggerFactory.getLogger(MunicipioService.class);

  private final AppProperties appProperties;

  private final List<Municipio> municipios;

  private final Map<Long, Municipio> municipiosPorId;

  public MunicipioService(AppProperties appProperties) {

    this.appProperties = appProperties;

    ObjectMapper mapper = new ObjectMapper();

    // O resource é o arquivo de municipios gerado pelo IBGE
    ClassPathResource resource = new ClassPathResource(this.appProperties.getMunicipiosFile());

    // Será lido como Input Stream independente do sistema de arquivo
    try (InputStream inputStream = resource.getInputStream()) {
      
      this.municipios = Collections.unmodifiableList(mapper.readValue(inputStream, new TypeReference<List<Municipio>>() { }));
      
      this.municipiosPorId = municipios.stream().collect(Collectors.toMap(Municipio::getId, Function.identity()));

      // Verifica municípios incompletos
      municipios.stream().filter(m -> m.getMicrorregiao() == null).forEach(System.out::println);

      LOGGER.debug("Total de municípios: {}", municipios.size());

      LOGGER.info("Cache de municipios: {}", municipiosPorId.size());

    } catch (JacksonException | IOException e) {
      LOGGER.error("Erro ao carregar arquivo de municípios: {}", this.appProperties.getMunicipiosFile(), e);

      throw new IllegalStateException("Não foi possível carregar os municípios.", e);
    }

  }

  public List<Municipio> listAll() {
    return municipios;
  }

  public Map<Long, String> mapAll() {
    return this.listAll().stream()
        .collect(Collectors.toMap(Municipio::getId, this::formatarNomeMunicipio, (existing, replacement) -> existing, LinkedHashMap::new));
  }

  private String formatarNomeMunicipio(Municipio municipio) {
    return municipio.getNome() + " - " + municipio.getMicrorregiao()
    .getMesorregiao()
    .getUf()
    .getSigla();
  }

  public Municipio findById(Long id) {
    return municipiosPorId.get(id);
  }

  public Optional<Municipio> findByNome(String nome) {
    return municipios.stream()
        .filter(m -> m.getNome().equalsIgnoreCase(nome))
        .findFirst();
  }  

}
