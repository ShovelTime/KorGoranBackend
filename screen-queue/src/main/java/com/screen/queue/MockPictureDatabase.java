package com.screen.queue;


import java.util.List;
import java.util.Map;

///Mock interface for the hypothetical Database, just used for developing against something.
public interface MockPictureDatabase {

    /*
    Current hypothetical structure of table
    PICTUREID: Integer PRIMARY KEY, generic key, maybe something else could be use that is of more relevance but right now this is fine.
    RUNNERID: Integer, according to webscraped data, this is just a number.
    USERID: String, who uploaded the picture.
    PICTURE: BLOB, contains the picture binary.
     */

    Map<String, List<byte[]>> getImageFromUser(String userID);
    Map<String, List<byte[]>> getImageForRunner(Integer runnerID);
    List<byte[]> getImageforRunnerFromUser(String userID, Integer runnerID);






}
