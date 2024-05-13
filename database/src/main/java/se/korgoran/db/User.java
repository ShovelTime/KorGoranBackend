package se.korgoran.db;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "USER")
public class User {
    @Id
    //@GeneratedValue(strategy = GenerationType.AUTO)
    private String userId;

    private String name;

    @JsonIgnore
    //FetchType lazy = laddar endast in om get anropas
    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH, CascadeType.REFRESH})
    @JoinTable(name = "USERS_RUNNER_MAPPING", joinColumns = @JoinColumn(name ="user_id"), inverseJoinColumns = @JoinColumn(name = "runner_id") )
    private Set<Runner> followedRunners = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserFollowedRunner> runners = new HashSet<>();

    @JsonCreator
    public User(){}
    @JsonCreator
    public User(@JsonProperty String userId, @JsonProperty String name){
        this.userId = userId;
        this.name = name;
    }


    public String getUserId(){
        return userId;
    }

    public void setUserId(String id){
        this.userId = id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }


    public Set<Runner> getFollowedRunners() {
        return followedRunners;
    }

    public void setFollowedRunners(Set<Runner> followedRunners) {
        this.followedRunners = followedRunners;
    }

    public void addFollowedRunner(Runner toAdd){
        followedRunners.add(toAdd);
        toAdd.getUsersFollowing().add(this);
    }

    public void removeFollowedRunner(Runner toRemove){
        followedRunners.removeIf(r -> Objects.equals(r.getPatchNumber(), toRemove.getPatchNumber()));
    }

    public void addFollowedRunner2(Runner toAdd, String customName){
        UserFollowedRunner r = new UserFollowedRunner(this, toAdd, customName);
        runners.add(r);
        toAdd.getUsers2().add(r);
    }

    public void removeFollowedRunner2(Runner toRemove){
        for (Iterator<UserFollowedRunner> it = runners.iterator(); it.hasNext();){
            UserFollowedRunner follow = it.next();
            if (follow.getUser().equals(this) && follow.getRunner().equals(toRemove)) {
                it.remove();
                follow.getRunner().getUsers2().remove(follow);
                follow.setUser(null);
                follow.setRunner(null);
            }
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;

        return userId.equals(user.userId);
    }

    @Override
    public int hashCode() {
        return userId.hashCode();
    }
}
