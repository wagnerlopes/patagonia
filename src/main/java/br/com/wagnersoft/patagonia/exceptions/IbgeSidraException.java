package br.com.wagnersoft.patagonia.exceptions;

public class IbgeSidraException extends RuntimeException {

  /** serialVersionUID. */
  private static final long serialVersionUID = 1L;

  public IbgeSidraException(String message) {
    super(message);
  }

  public IbgeSidraException(String message, Throwable cause) {
    super(message, cause);
  }

}
