package se.korgoran.helper;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserFollowedRunnerRepository extends JpaRepository<UserFollowedRunner, UserFollowedRunnerId> {


    List<UserFollowedRunner> findByUser_UserId(String userId);

    List<UserFollowedRunner> findByRunner_PatchNumber(Integer patchNumber);

    Optional<UserFollowedRunner> findByUser_UserIdAndRunner_PatchNumber(String userId, Integer patchNumber);




}
