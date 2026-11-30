package interview;

public final class RateException extends RuntimeException {
    public enum Code { INVALID_PAIR, UNSUPPORTED_PAIR, PROVIDER, NOT_IMPLEMENTED }

    private final Code code;

    public RateException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public Code code() {
        return code;
    }
}
