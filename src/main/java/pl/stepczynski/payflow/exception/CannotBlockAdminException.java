package pl.stepczynski.payflow.exception;

public class CannotBlockAdminException extends RuntimeException {
    public CannotBlockAdminException(String message) {
        super(message);
    }
}
