package pl.stepczynski.payflow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotMatchPasswordException.class)
    ResponseEntity<String> handleNotMatchPasswordException(NotMatchPasswordException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }

    @ExceptionHandler(EmailAlreadyExistException.class)
    ResponseEntity<String> handleEmailAlreadyExistException(EmailAlreadyExistException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(PhoneNumberAlreadyExistException.class)
    ResponseEntity<String> handlePhoneNumberAlreadyExistException(PhoneNumberAlreadyExistException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(AccountNotFoundException.class)
    ResponseEntity<String> handleAccountNotFoundException(AccountNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<String> handleUserNotFoundException(UserNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }

    @ExceptionHandler(UserAccountStatusException.class)
    ResponseEntity<String> handleUserAccountStatusException(UserAccountStatusException e) {
        return ResponseEntity
                .status(HttpStatus.LOCKED)
                .body(e.getMessage());
    }
}
