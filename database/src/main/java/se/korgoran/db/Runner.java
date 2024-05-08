package se.korgoran.db;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;


//https://medium.com/@arijit83work/manytomany-relationship-in-spring-boot-with-hibernate-and-jpa-35d7b4fdf3bf
//https://www.baeldung.com/spring-data-rest-relationships

@Entity
@Table(name = "RUNNER")
public class Runner {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer runnerId;
    private Integer patchNumber;

    //TODO: What if users want to enter their "own" name of runner? Like "Älsklingen"
    @Column(columnDefinition = "varchar(255) default 'John Snow'")
    private String name;
    @JsonIgnore
    @ManyToMany(mappedBy = "followedRunners", cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH, CascadeType.REFRESH})
    private Set<User> usersFollowing = new HashSet<>();

    public Runner(Integer patchNumber, String name){
        this.patchNumber = patchNumber;
        this.name = name;
    }
    public Runner(){}

    public void setID(Integer id){
        this.runnerId = id;
    }
    public Integer getID(){
        return runnerId;
    }
    public Integer getPatchNumber() {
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
    public Set<User> getUsersFollowing() { return usersFollowing; }
    public void setUsersFollowing(Set<User> users) {this.usersFollowing = users;}



}
