package se.korgoran.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value= HttpStatus.BAD_REQUEST, reason="Bad Request")  // 400
public class BadRequestException extends RuntimeException {
    public BadRequestException(String invalidUser) {
    }
}
