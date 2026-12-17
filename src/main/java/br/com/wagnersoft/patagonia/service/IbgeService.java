package br.com.wagnersoft.patagonia.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.com.wagnersoft.patagonia.integration.IbgeSidraClient;

/**
 * Serviço responsável por consultar o cliente da API SIDRA do IBGE.
 *
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Service
public class IbgeService {

  private static final Logger LOGGER = LoggerFactory.getLogger(IbgeService.class);

  private final Map<Long, Long> popCache = new ConcurrentHashMap<>();

  private final Map<Long, Double> pibCache = new ConcurrentHashMap<>();

  private final IbgeSidraClient client;

  public IbgeService(IbgeSidraClient client) {
    this.client = client;
  }

  public Long obterPopulacao(Long munId) {

    if (popCache.containsKey(munId)) {
      return popCache.get(munId);
    }

    Long populacao = client.obterPopulacao(munId);
    popCache.put(munId, populacao);

    LOGGER.debug("População (COD {}): {}", munId, populacao);
    return populacao;
  }

  public Double obterPib(Long munId) {

    if (pibCache.containsKey(munId)) {
      return pibCache.get(munId);
    }

    Double pib = client.obterPib(munId);
    pibCache.put(munId, pib);

    LOGGER.debug("PIB (COD {}): {}", munId, pib);
    return pib;
  }

}
