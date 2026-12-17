package br.com.wagnersoft.patagonia.config;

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

  private Babilonia babilonia;

  private IbgeSidra ibgeSidra;

  private String map;
  
  private String municipiosFile;

  private String versao;
  
  @Data
  public static class Babilonia {
    
    private String url;
    
    private String xApiKey;

    private Long timeout;
    
  }  

  @Data
  public static class IbgeSidra {
    
    private String url;

    private Long timeout;
    
  }  
  
}
