package br.com.wagnersoft.patagonia;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;


/**
 * Propriedades da aplicação definidas em application.yml.
 * 
 * <p>Apresentadas no html por exemplo {@code <span th:text="${appProperties.versao}">}.</p>
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Data
@ConfigurationProperties(prefix = "app")
@Component
public class AppProperties {

  private String map;
  
  private String urlBabilonia;

  private String versao;
  
}
