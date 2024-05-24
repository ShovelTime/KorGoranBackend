package se.korgoran.db;

public class AlreadyCreatedException extends RuntimeException{
    AlreadyCreatedException(String id){super("Asset already created with id " + id + ". Use put instead to update.");}
}
