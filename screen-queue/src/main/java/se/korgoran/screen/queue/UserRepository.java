package se.korgoran.screen.queue;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.JpaRepository;
import se.korgoran.db.User;

@EntityScan(basePackages = "se.korgoran.db", basePackageClasses = User.class)
public interface UserRepository extends JpaRepository<User, String> {
}