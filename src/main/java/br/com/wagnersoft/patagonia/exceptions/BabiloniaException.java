package br.com.wagnersoft.patagonia.exceptions;

public class BabiloniaException extends RuntimeException {

  /** serialVersionUID. */
  private static final long serialVersionUID = 1L;

  public BabiloniaException(String message) {
    super(message);
  }

  public BabiloniaException(String message, Throwable cause) {
    super(message, cause);
  }

}
