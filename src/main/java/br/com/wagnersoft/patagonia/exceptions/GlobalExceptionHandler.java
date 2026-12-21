package br.com.wagnersoft.patagonia.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Ponto central de controle de exceções na aplicação. 
 * 
 * @since 1.0
 * @version 1.0
 * @author Wagner Lopes
 */
import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice(annotations = Controller.class)
public class GlobalExceptionHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(BabiloniaException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public String handleBabiloniaException(BabiloniaException ex, Model model, HttpServletRequest request) {

    LOGGER.warn("Erro Babilonia: {}", ex.getMessage());

    prepareModel(model, "Erro na consulta Babilonia", ex.getMessage(), "API Babilonia", request);

    return "exception";
  }


  @ExceptionHandler(IbgeSidraException.class)
  @ResponseStatus(HttpStatus.BAD_GATEWAY)
  public String handleSidraException(IbgeSidraException ex, Model model, HttpServletRequest request) {

    LOGGER.error("Erro IBGE SIDRA", ex);

    prepareModel(model, "Erro na consulta ao IBGE", ex.getMessage(), "IBGE - SIDRA", request);

    return "exception";
  }

  @ExceptionHandler(GeodesiaException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public String handleGeodesiaException(GeodesiaException ex, Model model, HttpServletRequest request) {

    LOGGER.warn("Erro na Geodesia: {}", ex.getMessage());

    prepareModel(model, "Erro no processamento geodésico", ex.getMessage(), "Geodesia", request);

    return "exception";
  }


  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public String handleAll(Exception ex, Model model, HttpServletRequest request) {

    LOGGER.error("Erro inesperado no Patagonia", ex);

    prepareModel(model, "Erro inesperado", "Não foi possível concluir a operação solicitada.", "Patagonia", request);

    return "exception";
  }

  private void prepareModel(
      Model model,
      String title,
      String message,
      String type,
      HttpServletRequest request) {

    model.addAttribute("etitle", title);
    model.addAttribute("emsg", message);
    model.addAttribute("etype", type);

    String path = request.getRequestURI();
    String contextPath = request.getContextPath();

    String relativePath = path.substring(contextPath.length());

    boolean geodesia = relativePath.equals("/geodesia") || relativePath.startsWith("/geodesia/");

    model.addAttribute("eback", geodesia ? "/geodesia" : "/");

    model.addAttribute("ebackLabel", geodesia ? "Voltar à Geodesia" : "Página inicial");

    model.addAttribute("ebackIcon", geodesia ? "bi bi-map" : "bi bi-house");
  }

}
