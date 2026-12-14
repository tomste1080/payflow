package pl.stepczynski.payflow.exception;

public class InvalidRecipientAccountException extends RuntimeException {
    public InvalidRecipientAccountException(String message) {
        super(message);
    }
}
