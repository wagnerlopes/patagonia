package br.com.wagnersoft.patagonia.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.ToString;

/**
 * Município padrão IBGE.
 * 
 * @since 1.0.o
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Data
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class Municipio {

  private Long id;

  private String nome;

  private Microrregiao microrregiao;

  @JsonProperty("regiao-imediata")
  private RegiaoImediata regiaoImediata;

}
