package pl.stepczynski.payflow.exception;

public class NotEnoughCashBalanceException extends RuntimeException {
    public NotEnoughCashBalanceException(String message) {
        super(message);
    }
}
