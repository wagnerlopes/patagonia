package br.com.wagnersoft.patagonia.exceptions;

public class GeodesiaException extends RuntimeException {

    /** serialVersionUID. */
  private static final long serialVersionUID = 1L;

    public GeodesiaException(String message) {
        super(message);
    }

    public GeodesiaException(String message, Throwable cause) {
        super(message, cause);
    }

}