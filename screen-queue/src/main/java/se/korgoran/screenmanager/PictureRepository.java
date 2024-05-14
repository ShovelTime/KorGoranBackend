package se.korgoran.screenmanager;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PictureRepository extends JpaRepository<DBPicture, DBPictureIdentifier> {
}
