package letit;

public class LetItException extends RuntimeException {
    public LetItException(String message) {
        super(message);
    }

    public LetItException(String message, Throwable cause) {
        super(message, cause);
    }
}
