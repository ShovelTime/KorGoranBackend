package se.korgoran.db;


import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "USER")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    private String name;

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
