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
    @Column(name = "patch_number", columnDefinition = "INT DEFAULT 0") // Lade till columnDefinition = "INT DEFAULT 0" pga ett error. Det hjälpte inte
    private Integer patchNumber;

    @Column(name = "name", columnDefinition = "varchar(255) default 'John Snow'")
    private String name;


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
