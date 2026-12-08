package interview;

/** A rate request failure with a code that identifies the reason. */
public final class RateException extends RuntimeException {
  /** Failure categories used by the rate service and its adapters. */
  public enum Code {
    INVALID_PAIR,
    UNSUPPORTED_PAIR,
    PROVIDER,
    NOT_IMPLEMENTED
  }

  private final Code code;

  public RateException(Code code, String message) {
    super(message);
    this.code = code;
  }

  public Code code() {
    return code;
  }
}
