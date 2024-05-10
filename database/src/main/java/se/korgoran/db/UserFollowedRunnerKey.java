package se.korgoran.db;
/*
import java.io.Serializable;
import java.util.Objects;

public class UserFollowedRunnerKey implements Serializable{

    private String userId;
    private Integer runnerPatchNumber;

    public UserFollowedRunnerKey() {
    }

    public UserFollowedRunnerKey(User u, Runner r){
        userId = u.getUserId();
        runnerPatchNumber = r.getPatchNumber();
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
*/