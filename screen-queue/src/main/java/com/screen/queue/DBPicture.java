package com.screen.queue;

import jakarta.persistence.*;
import org.springframework.web.multipart.MultipartFile;


@Entity
@IdClass(DBPictureIdentifier.class)
public class DBPicture {



    public DBPicture(Integer runnerID, String userID, byte[] imageData, String imageType)
    {
        this.runnerID = runnerID;
        this.userID = userID;
        this.imageData = imageData;
        this.imageType = imageType;
    }

    public DBPicture(Integer runnerID)
    {
        this.runnerID = runnerID;
    }
    public DBPicture(String userID)
    {
        this.userID = userID;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long pictureID;
    @Id
    private Integer runnerID;
    @Id
    private String userID;

    @Column(length = 16777215)
    @Lob
    private byte[] imageData;

    private String imageType;

    public DBPicture() {

    }


    public byte[] getImageData() {
        return imageData;
    }

    public Long getPictureID() {
        return pictureID;
    }

    public Integer getRunnerID() {
        return runnerID;
    }

    public String getUserID() {
        return userID;
    }

    public String getImageType() {
        return imageType;
    }
}
