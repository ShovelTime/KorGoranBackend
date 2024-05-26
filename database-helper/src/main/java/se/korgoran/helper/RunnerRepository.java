package se.korgoran.helper;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RunnerRepository extends JpaRepository<Runner, Integer> {


    Runner findByPatchNumber(Integer patchNumber);


}
