package com.screen.queue;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.springframework.web.multipart.MultipartFile;

@Entity
public class DBPicture {

    public DBPicture(Integer runnerID, String userID, MultipartFile imageData)
    {
        this.runnerID = runnerID;
        this.userID = userID;
        this.imageData = imageData;
    }
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer pictureID;
    private Integer runnerID;
    private String userID;
    private MultipartFile imageData;


    public byte[] getImageData() {
        return imageData;
    }

    public Integer getPictureID() {
        return pictureID;
    }

    public Integer getRunnerID() {
        return runnerID;
    }

    public String getUserID() {
        return userID;
    }
}
