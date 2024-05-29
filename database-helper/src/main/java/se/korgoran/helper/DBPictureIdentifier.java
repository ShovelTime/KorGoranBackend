package se.korgoran.helper;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

public class DBPictureIdentifier implements Serializable {

    public DBPictureIdentifier(Integer runnerID, String userID) {
        this.runnerID = runnerID;
        this.userID = userID;
    }
    public DBPictureIdentifier(Long pictureID ,Integer runnerID, String userID) {
        this.pictureID = pictureID;
        this.runnerID = runnerID;
        this.userID = userID;
    }

    public DBPictureIdentifier() {

    }

    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long pictureID;

    private Integer runnerID;
    private String userID;

    public Long getPictureID() {
        return pictureID;
    }

    public Integer getRunnerID() {
        return runnerID;
    }

    public String getUserID() {
        return userID;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DBPictureIdentifier that = (DBPictureIdentifier) o;
        return Objects.equals(pictureID, that.pictureID) && Objects.equals(runnerID, that.runnerID) && Objects.equals(userID, that.userID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pictureID, runnerID, userID);
    }
}
