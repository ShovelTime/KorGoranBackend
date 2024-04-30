package se.korgoran.db;

//https://spring.io/guides/tutorials/rest HTTP is the Platform
public class IdNotFoundException extends RuntimeException {

    IdNotFoundException(Integer id){
        super("Could not find ID " + id);
    }
}
