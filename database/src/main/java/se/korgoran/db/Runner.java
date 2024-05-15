package se.korgoran.db;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;


//https://medium.com/@arijit83work/manytomany-relationship-in-spring-boot-with-hibernate-and-jpa-35d7b4fdf3bf
//https://www.baeldung.com/spring-data-rest-relationships

@Entity
@Table(name = "RUNNER")
public class Runner {

    @Id
    @Column(name = "patch_number")
    private Integer patchNumber;

    //TODO: What if users want to enter their "own" name of runner? Like "Älsklingen"
    @Column(name = "name", columnDefinition = "varchar(255) default 'John Snow'")
    private String name;

    /*
    @JsonIgnore
    @ManyToMany(mappedBy = "followedRunners", cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH, CascadeType.REFRESH})
    private Set<User> usersFollowing = new HashSet<>();
    */
    @JsonIgnore
    @OneToMany(mappedBy = "runner", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserFollowedRunner> users = new HashSet<>();

    @JsonCreator
    public Runner(){}
    @JsonCreator
    public Runner(@JsonProperty Integer patchNumber, @JsonProperty String name){
        this.patchNumber = patchNumber;
        this.name = name;
    }

    public Integer getPatchNumber(){
        return patchNumber;
    }

    public void setPatchNumber(Integer patchNumber) {
        this.patchNumber = patchNumber;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }


    // public Set<User> getUsersFollowing() { return usersFollowing; }
    //public void setUsersFollowing(Set<User> users) {this.usersFollowing = users;}

    @JsonIgnore
    public Set<UserFollowedRunner> getUsers2() {
        return users;
    }

    public void setUsers2(Set<UserFollowedRunner> users) {
        this.users = users;
    }

    public void addFollowingUser(UserFollowedRunner u){
        users.add(u);
    }
    @Override
    public boolean equals(Object o){
        if (this == o)
            return true;
        if (o instanceof Runner r){
            return this.patchNumber.equals(r.patchNumber);
        }
        return false;
    }
    @Override
    public int hashCode(){
        return patchNumber.hashCode();
    }


}
