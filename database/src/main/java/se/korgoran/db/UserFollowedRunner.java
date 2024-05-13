package se.korgoran.db;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "user_followed_runner")

public class UserFollowedRunner {
    @EmbeddedId
    private UserFollowedRunnerKey id;
    @ManyToOne
    @MapsId("userId")
    private User user;
    @ManyToOne
    @MapsId("runnerPatchNumber")
    private Runner runner;
    @Column(nullable = false)
    private String userSetRunnerName;

    public UserFollowedRunner(){}

    public UserFollowedRunner(User user, Runner runner, String name){
        this.user = user;
        this.runner = runner;
        this.userSetRunnerName = name;
        this.id = new UserFollowedRunnerKey(user.getUserId(), runner.getPatchNumber());
    }

    public UserFollowedRunnerKey getId() {
        return id;
    }

    public void setId(UserFollowedRunnerKey id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Runner getRunner() {
        return runner;
    }

    public void setRunner(Runner runner) {
        this.runner = runner;
    }

    public String getUserSetRunnerName() {
        return userSetRunnerName;
    }

    public void setUserSetRunnerName(String userSetRunnerName) {
        this.userSetRunnerName = userSetRunnerName;
    }
    @Override
    public boolean equals(Object o){
        if (this == o){
            return true;
        }

        if (o instanceof UserFollowedRunner k){
            return this.user.equals(k.user) && this.runner.equals(k.runner);
        }
        return false;

    }

    @Override
    public int hashCode(){
        return Objects.hash(user, runner);
    }

}
