package se.korgoran.helper;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public interface PictureRepository extends JpaRepository<DBPicture, DBPictureIdentifier> {

    List<DBPicture> findPicturesWithRunnerFromUsers(int runnerID, Collection<String> userIDs);
}
