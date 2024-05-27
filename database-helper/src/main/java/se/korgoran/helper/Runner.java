package se.korgoran.helper;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


//https://medium.com/@arijit83work/manytomany-relationship-in-spring-boot-with-hibernate-and-jpa-35d7b4fdf3bf
//https://www.baeldung.com/spring-data-rest-relationships

@Entity
@Table(name = "RUNNER")
public class Runner implements Comparable<Runner> {
    public static final int AMOUNT_OF_CHECKPOINTS = 4;
    @Id
    @Column(name = "patch_number", columnDefinition = "INT DEFAULT 0") // Lade till columnDefinition = "INT DEFAULT 0" pga ett error. Det hjälpte inte
    private Integer patchNumber;
    @Column(name = "name", columnDefinition = "varchar(255) default 'John Snow'")
    private String name;
    @Column(name = "last_checkpoint")
    private Integer lastCheckpoint;
    @JsonIgnore
    @Column(name = "seen_images")
    private Integer seenImages;
    @ElementCollection
    private List<Long> checkpointTimes;
    @JsonIgnore
    @OneToMany(mappedBy = "runner", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserFollowedRunner> users = new HashSet<>();

    @JsonCreator
    public Runner(){}
    @JsonCreator
    public Runner(@JsonProperty Integer patchNumber, @JsonProperty String name){
        this.patchNumber = patchNumber;
        this.name = name;
        checkpointTimes = new ArrayList<>(AMOUNT_OF_CHECKPOINTS);
        seenImages = 0;
        lastCheckpoint = 0;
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

    @JsonIgnore
    public Set<UserFollowedRunner> getUsers() {
        return users;
    }

    public void setUsers(Set<UserFollowedRunner> users) {
        this.users = users;
    }

    public void addFollowingUser(UserFollowedRunner u){
        users.add(u);
    }

    public Integer getLastCheckpoint() {
        return lastCheckpoint;
    }

    public void setLastCheckpoint(Integer lastCheckpoint) {
        this.lastCheckpoint = lastCheckpoint;
    }

    public void incrementLastCheckpoint(){
        lastCheckpoint++;
    }

    public Integer getSeenImages() {
        return seenImages;
    }

    public void setSeenImages(Integer seenImages) {
        this.seenImages = seenImages;
    }

    public void incrementSeenImages(){
        seenImages++;
    }

    public List<Long> getCheckpointTimes() {
        return checkpointTimes;
    }

    public void setCheckpointTimes(List<Long> checkpointTimes) {
        this.checkpointTimes = checkpointTimes;
    }

    @Override
    public boolean equals(Object o){
        if (o == null)
            return false;
        if (this == o)
            return true;
        if (o instanceof Runner r){
            return this.patchNumber.equals(r.patchNumber);
        }
        if(o instanceof Integer i)
            return this.patchNumber.equals(i);
        return false;
    }
    @Override
    public int hashCode(){
        return patchNumber.hashCode();
    }


    @Override
    public int compareTo(Runner runner) {
        return patchNumber.compareTo(runner.getPatchNumber());
    }
}
