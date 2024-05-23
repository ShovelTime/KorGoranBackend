package se.korgoran.db;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class NoFoundFollowAdvice {
    @ResponseBody
    @ExceptionHandler
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    ResponseEntity<String> noFoundFollowHandler(NoFoundFollowException ex){
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }
}
