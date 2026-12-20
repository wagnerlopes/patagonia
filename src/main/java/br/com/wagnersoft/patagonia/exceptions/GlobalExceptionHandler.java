package br.com.wagnersoft.patagonia.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Ponto central de controle de exceções na aplicação. 
 * 
 * @since 1.0
 * @version 1.0
 * @author Wagner Lopes
 */
@ControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(Exception.class)
  public String handleAll(Exception ex, Model model) {
    model.addAttribute("emsg", ex.getMessage());
    return "index";
  }

  @ExceptionHandler(IbgeSidraException.class)
  public String handleSidraException(IbgeSidraException ex, Model model) {
    LOGGER.error("{}", ex);
    model.addAttribute("emsg", ex.getMessage());
    return "index";
  }

}
