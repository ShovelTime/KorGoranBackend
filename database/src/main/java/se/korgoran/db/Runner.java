package se.korgoran.db;

import jakarta.persistence.*;

import java.util.List;
import java.util.Set;

@Entity
@Table(name = "RUNNER")
public class Runner {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
    private Integer runnerPatchNumber;


    //https://medium.com/@arijit83work/manytomany-relationship-in-spring-boot-with-hibernate-and-jpa-35d7b4fdf3bf
    // https://www.baeldung.com/spring-data-rest-relationships
    @ManyToMany(mappedBy = "followedRunners")
    Set<User> usersFollowing;

    public Runner(Integer runnerPatchNumber){
        this.runnerPatchNumber = runnerPatchNumber;
    }
    public Runner(){}


    public void setID(Integer id){
        this.id = id;
    }

    public Integer getID(){
        return id;
    }

    public Integer getRunnerPatchNumber() {
        return runnerPatchNumber;
    }

    public void setRunnerPatchNumber(Integer runnerPatchNumber) {
        this.runnerPatchNumber = runnerPatchNumber;
    }

    public Set<User> getUsersFollowing() { return usersFollowing; }
    public void setUsersFollowing(Set<User> users) {this.usersFollowing = users;}



}
