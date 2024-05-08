package se.korgoran.db;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RunnerRepository extends JpaRepository<Runner, Integer> {

    //TODO: borde finnas en find by patchNumber.
    List<Runner> findByUsersFollowing_UserId(Integer userId);
}
