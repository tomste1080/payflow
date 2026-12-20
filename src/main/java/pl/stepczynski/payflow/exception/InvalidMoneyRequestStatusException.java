package pl.stepczynski.payflow.exception;

public class InvalidMoneyRequestStatusException extends RuntimeException {
    public InvalidMoneyRequestStatusException(String message) {
        super(message);
    }
}
