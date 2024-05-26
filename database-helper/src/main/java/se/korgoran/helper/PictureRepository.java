package se.korgoran.helper;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PictureRepository extends JpaRepository<DBPicture, DBPictureIdentifier> {
}
