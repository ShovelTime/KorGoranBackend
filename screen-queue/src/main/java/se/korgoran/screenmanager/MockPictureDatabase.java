package se.korgoran.screenmanager;


import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

///Mock interface for the hypothetical Database, just used for developing against something.
public interface MockPictureDatabase {

    /*
    Current hypothetical structure of table
    PICTUREID: Integer PRIMARY KEY, generic key, maybe something else could be use that is of more relevance but right now this is fine.
    RUNNERID: Integer, according to webscraped data, this is just a number.
    USERID: String, who uploaded the picture.
    PICTURE: BLOB, contains the picture binary.
     */

    Optional<Map<Integer, List<byte[]>>> getImageFromUser(String userID);
    Optional<Map<String, List<byte[]>>> getImageForRunner(int runnerID);
    Optional<List<byte[]>> getImageforRunnerFromUser(String userID, int runnerID);

    boolean postToDatabase(String userID, Integer runnerID, MultipartFile image) throws IOException;






}
