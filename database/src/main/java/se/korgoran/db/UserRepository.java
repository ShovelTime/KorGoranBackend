package se.korgoran.db;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Integer>{
    List<User> findByFollowedRunners_RunnerId(Integer runnerId);
}
