package pl.stepczynski.payflow.exception;

public class DailyLimitExceedException extends RuntimeException {
    public DailyLimitExceedException(String message) {
        super(message);
    }
}
