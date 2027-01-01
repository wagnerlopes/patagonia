package br.com.wagnersoft.patagonia.controller;

import java.io.IOException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.wagnersoft.patagonia.service.IbgeService;
import br.com.wagnersoft.patagonia.service.MunicipioService;
import jakarta.servlet.http.HttpSession;

/** 
 * Controller Spring MVC responsável por gerenciar as requisições relacionadas aos <strong>municípios</strong>.
 * <p>
 * Centraliza os endpoints referentes a consulta de <strong>municípios</strong> através do caminho base {@code /municipio}.
 * </p>
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Controller
public class IndexController {

  private static final Logger LOGGER = LoggerFactory.getLogger(IndexController.class);

  @Autowired
  private IbgeService ibgeSvc;

  @Autowired
  private MunicipioService munSvc;

  @ModelAttribute("allMunicipios")
  public Map<Long, String> allMunicipios() {
    return munSvc.mapAll();
  }

  @GetMapping("/")
  public String index(HttpSession session, Model model) throws IOException {

    LOGGER.info("+++ Index +++");

    session.setMaxInactiveInterval(0);
    model.addAttribute("menu", "index");

    this.obterInformacoesMunicipais(3524006L, model);

    return "index";
  }

  @GetMapping("/municipio")
  public String obterMunicipio(@RequestParam("id") Long id, Model model) {

    this.obterInformacoesMunicipais(id, model);

    return "index";
  }

  @GetMapping("/about")
  public String about() {
    return "about";
  }

  private void obterInformacoesMunicipais(Long id, Model model) {
    model.addAttribute("municipio", munSvc.findById(id));
    model.addAttribute("populacao", ibgeSvc.obterPopulacao(id));
    model.addAttribute("pib", ibgeSvc.obterPib(id) * 1000);
  }

}
