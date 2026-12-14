package pl.stepczynski.payflow.exception;

public class UserAccountStatusException extends RuntimeException {
    public UserAccountStatusException(String message) {
        super(message);
    }
}
