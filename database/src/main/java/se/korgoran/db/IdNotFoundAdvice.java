package se.korgoran.db;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

//https://spring.io/guides/tutorials/rest HTTP is the Platform
@ControllerAdvice
public class IdNotFoundAdvice {

    @ResponseBody
    @ExceptionHandler(IdNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String idNotFoundHandler(IdNotFoundException ex){
        return "WOOPSIE!! " + ex.getMessage();
    }
}
