package se.korgoran.db;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

@Entity
@Table(name = "USER")
public class User {


    @Id
    @Column(name = "user_id")
    private String userId;
    @Column(name = "name")
    private String name;

    @JsonIgnore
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


    public void removeFollowedRunner(Runner toRemove){
        for (Iterator<UserFollowedRunner> it = runners.iterator(); it.hasNext();){
            UserFollowedRunner follow = it.next();
            if (follow.getUser().equals(this) && follow.getRunner().equals(toRemove)) {
                it.remove();
                follow.getRunner().getUsers().remove(follow);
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
