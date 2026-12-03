package br.com.wagnersoft.patagonia.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.ToString;

/**
 * Região intermediária padrão IBGE.
 * 
 * <p>Antiga mesorregião no padrão adotado pelo IBGE.</p> 
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Data
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegiaoIntermediaria {

  private Integer id;

  private String nome;

  @JsonProperty("UF")
  private Uf uf;

}
