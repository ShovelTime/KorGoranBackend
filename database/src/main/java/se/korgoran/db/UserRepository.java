package se.korgoran.db;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, String>{
    List<User> findByFollowedRunners_PatchNumber(Integer runnerId);
}
