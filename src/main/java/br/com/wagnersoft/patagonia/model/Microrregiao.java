package br.com.wagnersoft.patagonia.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.ToString;

/**
 * Microrregião padrão IBGE.
 * 
 * @since 1.0.0
 * @version 1.0.0
 * @author Wagner Lopes
 */
@Data
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class Microrregiao {

  private Integer id;

  private String nome;

  private Mesorregiao mesorregiao;

}
