package se.korgoran.screen.queue;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PictureRepository extends JpaRepository<DBPicture, DBPictureIdentifier> {
}
