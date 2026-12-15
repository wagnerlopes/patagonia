package br.com.wagnersoft.patagonia.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.com.wagnersoft.patagonia.integration.BabiloniaClient;
import jakarta.annotation.PostConstruct;

/**
 * Serviço responsável por gerenciar as informações de localidade recebidas da API Babilônia..
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Service
public class LocalidadeService {

  private static final Logger LOGGER = LoggerFactory.getLogger(LocalidadeService.class);

  private final BabiloniaClient client;

  private Map<Integer, String> cache;

  public LocalidadeService(BabiloniaClient client) {
    this.client = client;
  }

  public Map<Integer, String> mapAll() {
    return this.cache;
  }

  @PostConstruct
  public void initCache() {
    this.cache = client.obterLocalidades();
    LOGGER.info("Cache de localidades: {}",  cache.isEmpty() ? "N/D" : cache.size());
  }

}
