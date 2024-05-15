package se.korgoran.db;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserFollowedRunnerRepository extends JpaRepository<UserFollowedRunner, UserFollowedRunnerId> {


    List<UserFollowedRunner> findByUser_UserId(String userId);

    List<UserFollowedRunner> findByRunner_PatchNumber(Integer patchNumber);



}
