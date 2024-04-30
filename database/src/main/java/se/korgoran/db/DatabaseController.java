package se.korgoran.db;
import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.util.stream.Collectors;
import java.util.List;



@Controller
@RequestMapping(path="/db")
public class DatabaseController {
    @Autowired
    private UserRepository repo;

    @PostMapping(path="/add")
    public @ResponseBody String addNewUser(@RequestParam String name) {
        User u = new User();
        u.setName(name);
        repo.save(u);
        return "Saved " + name;
    }

    @GetMapping(path="/users")
    public @ResponseBody CollectionModel<EntityModel<User>> getAllUsers(){
        List<EntityModel<User>> users = repo.findAll().stream().map(user -> EntityModel.of(user,
                linkTo(methodOn(DatabaseController.class).findUserByID(user.getID())).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).getAllUsers()).withRel("users"))).collect(Collectors.toList());

        return CollectionModel.of(users, linkTo(methodOn(DatabaseController.class).getAllUsers()).withSelfRel());
    }

    @GetMapping(path="/users/{id}")
    public @ResponseBody EntityModel<User> findUserByID(@PathVariable Integer id) {
        User user = repo.findById(id).orElseThrow(() -> new IdNotFoundException(id));

        //RESTful linking
        return EntityModel.of(user,
                linkTo(methodOn(DatabaseController.class).findUserByID(id)).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).getAllUsers()).withRel("users")
        );
    }


}
