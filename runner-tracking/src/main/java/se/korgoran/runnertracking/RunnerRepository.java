package se.korgoran.runnertracking;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.JpaRepository;
import se.korgoran.db.Runner;

@EntityScan(basePackages = "se.korgoran.db")
public interface RunnerRepository extends JpaRepository<Runner, Integer> {

}
