package br.com.wagnersoft.patagonia.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import br.com.wagnersoft.patagonia.service.MunicipioService;

/** 
 * Controller Spring MVC responsável por gerenciar as requisições relacionadas ao contexto de geodésia no mapa OSM.
 * <p>
 * Centraliza o endpoint referentes ao mapa OSM através do caminho base {@code /geodesia}.
 * </p>
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Controller
@RequestMapping("/geodesia")
public class GeodesiaController {

  private static final Logger LOGGER = LoggerFactory.getLogger(GeodesiaController.class);

  @Autowired
  private MunicipioService munSvc;

  @ModelAttribute("allMunicipios")
  public Map<Long, String> allMunicipios() {
    return munSvc.mapAll();
  }

  @GetMapping
  public String geodesia(Model model) {

    LOGGER.info("+++ Geodesia +++");

    model.addAttribute("menu", "geodesia");

    return "geodesia";
  }

}
