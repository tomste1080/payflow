package pl.stepczynski.payflow.exception;

public class SameTransferAccountException extends RuntimeException {
    public SameTransferAccountException(String message) {
        super(message);
    }
}
