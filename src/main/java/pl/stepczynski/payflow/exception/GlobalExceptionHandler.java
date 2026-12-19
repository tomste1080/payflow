package pl.stepczynski.payflow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotMatchPasswordException.class)
    ProblemDetail handleBadRequest(NotMatchPasswordException e) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", e);
    }

    @ExceptionHandler({PhoneNumberAlreadyExistException.class, EmailAlreadyExistException.class})
    ProblemDetail handleConflict(RuntimeException e) {
        return problem(HttpStatus.CONFLICT, "Resource already exists", e);
    }

    @ExceptionHandler({AccountNotFoundException.class, UserNotFoundException.class})
    ProblemDetail handleNotFound(RuntimeException e) {
        return problem(HttpStatus.NOT_FOUND, "Resource not found", e);
    }

    @ExceptionHandler({UserAccountStatusException.class, DisabledException.class})
    ProblemDetail handleForbidden(UserAccountStatusException e) {
        return problem(HttpStatus.FORBIDDEN, "Account is blocked", e);
    }

    @ExceptionHandler({NotEnoughCashBalanceException.class,
            SameTransferAccountException.class,
            InvalidRecipientAccountException.class,
            DailyLimitExceedException.class})
    ProblemDetail handleUnprocessableContent(RuntimeException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Operation not allowed",e);
    }

    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail handleUnauthorized(RuntimeException e) {
        return problem(HttpStatus.UNAUTHORIZED, "Invalid credentials", e);
    }

    private ProblemDetail problem(HttpStatus status, String title, RuntimeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setTitle(title);
        return problem;
    }
}
