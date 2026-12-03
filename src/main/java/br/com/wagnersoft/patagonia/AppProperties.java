package br.com.wagnersoft.patagonia;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;


/**
 * Propriedades da aplicação definidas no arquivo yaml .
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@ConfigurationProperties(prefix = "app")
@Component
@Data
public class AppProperties {

  private String map;
  
  private String urlBabilonia;

}
