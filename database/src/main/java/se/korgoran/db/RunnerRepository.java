package se.korgoran.db;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RunnerRepository extends JpaRepository<Runner, Integer> {

    public List<Runner> findRunnersByUserId(Integer userID);
}
