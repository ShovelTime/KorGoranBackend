package se.korgoran.db;


import jakarta.persistence.*;


import java.util.List;
import java.util.Objects;
import java.util.Set;


@Entity
@Table(name = "USER")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    private String name;

    //FetchType lazy = laddar endast in om get anropas
    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH, CascadeType.REFRESH })
    @JoinTable(name = "USERS_RUNNER_MAPPING", joinColumns = @JoinColumn(name ="user_id"), inverseJoinColumns = @JoinColumn(name = "runner_id") )
    private Set<Runner> followedRunners;

    //TODO: google subID String

    public Integer getID(){
        return id;
    }

    public void setID(Integer id){
        this.id = id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;

        if (!id.equals(user.id)) return false;
        return Objects.equals(name, user.name);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
