package br.com.wagnersoft.patagonia;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot {@link ApplicationRunner} implementation.
 * 
 * <p> Parâmetros JVM necessários para rodar aplicação:
 * <ul>
 * <li>-Djavax.net.ssl.trustStore=C:/Users/USUARIO/.keys/truststore.jks
 * <li>-Djavax.net.ssl.trustStorePassword=wl1234
 * </ul>
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@SpringBootApplication
public class Patagonia implements ApplicationRunner {

  private static final Logger LOGGER = LoggerFactory.getLogger(Patagonia.class);

  @Override
  public void run(ApplicationArguments args) throws Exception {
    try {
      if (args.containsOption("skipInit")) {
        LOGGER.warn("Inicialização de dados ignorada por parâmetro.");
        return;
      }
    } catch (Exception e) {
      LOGGER.error("Erro na inicialização da aplicação: {}", e);
    }
  }

  public static void main(String[] args) {
    LOGGER.info("Patagonia iniciando...");
    SpringApplication.run(Patagonia.class, args);
  }

}
