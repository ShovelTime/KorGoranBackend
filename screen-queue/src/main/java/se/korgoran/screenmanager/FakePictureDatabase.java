package se.korgoran.screenmanager;

import org.springframework.lang.NonNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

public class FakePictureDatabase implements MockPictureDatabase {

    private Map<Integer, Map<String, List<byte[]>>> dbRunnerUser = new HashMap<>(); // RunnerID, <UserID, IMG>
    private Map<String, Map<Integer, List<byte[]>>> dbUserRunner = new HashMap<>(); // UserID, <RunnerID, IMG>

    @Override
    public Optional<Map<Integer, List<byte[]>>> getImageFromUser(String userID) {
        return Optional.ofNullable(dbUserRunner.get(userID));
    }

    @Override
    public Optional<Map<String, List<byte[]>>> getImageForRunner(int runnerID) {
        return Optional.ofNullable(dbRunnerUser.get(runnerID));
    }

    @Override
    public Optional<List<byte[]>> getImageforRunnerFromUser(String userID, int runnerID) {
        return Optional.ofNullable(dbRunnerUser.getOrDefault(runnerID, new HashMap<>()).get(userID));

    }

    @Override
    @NonNull
    public boolean postToDatabase(String userID, Integer runnerID, MultipartFile image) throws IOException {
        byte[] imgDat = image.getBytes();
        Map<String, List<byte[]>> userMap = dbRunnerUser.getOrDefault(runnerID, new HashMap<>());
        List<byte[]> pictureList = userMap.getOrDefault(userID, new ArrayList<>());
        pictureList.add(imgDat);
        userMap.putIfAbsent(userID ,pictureList);
        dbRunnerUser.putIfAbsent(runnerID , userMap);

        Map<Integer, List<byte[]>> runnerMap = dbUserRunner.getOrDefault(userID, new HashMap<>());
        pictureList = runnerMap.getOrDefault(runnerID, new ArrayList<>());
        pictureList.add(imgDat);
        runnerMap.putIfAbsent(runnerID, pictureList);
        dbUserRunner.putIfAbsent(userID ,runnerMap);

        return true;

    }
}
