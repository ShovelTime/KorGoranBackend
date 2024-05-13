package se.korgoran.db;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
@Embeddable
public class UserFollowedRunnerKey implements Serializable{
    @Column(name = "user_id")
    private String userId;
    @Column(name = "patch_number")
    private Integer runnerPatchNumber;

    public UserFollowedRunnerKey() {
    }

    public UserFollowedRunnerKey(String userId, Integer runnerPatchNumber){
        this.userId = userId;
        this.runnerPatchNumber = runnerPatchNumber;
    }

    @Override
    public boolean equals(Object o){
        if (this == o)
                return true;

        if (o instanceof UserFollowedRunnerKey k){
            return this.runnerPatchNumber.equals(k.runnerPatchNumber) && this.userId.equals(k.userId);
        }

        return false;
    }

    @Override
    public int hashCode(){
        return Objects.hash(runnerPatchNumber, userId);
    }




}
