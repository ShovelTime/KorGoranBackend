package se.korgoran.helper;

import java.io.Serializable;
import java.util.Objects;

public class UserFollowedRunnerId implements Serializable{
    private String user;
    private Integer runner;

    public UserFollowedRunnerId() {
    }

    public UserFollowedRunnerId(String user, Integer runner){
        this.user = user;
        this.runner = runner;
    }

    @Override
    public boolean equals(Object o){
        if (this == o)
                return true;
        if (o instanceof UserFollowedRunnerId k){
            return this.runner.equals(k.runner) && this.user.equals(k.user);
        }
        return false;
    }

    @Override
    public int hashCode(){
        return Objects.hash(runner, user);
    }




}
