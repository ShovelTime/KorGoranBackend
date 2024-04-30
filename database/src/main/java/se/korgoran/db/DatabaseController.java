package se.korgoran.db;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.util.stream.Collectors;
import java.util.List;

//TODO: make a modelcreator instead to make code easier
//https://spring.io/guides/tutorials/rest

@Controller
@RequestMapping(path="/db")
public class DatabaseController {

    private final UserRepository repo;
    private final UserModelAssembler assembler;

    DatabaseController(UserRepository repo, UserModelAssembler assembler){
        this.repo = repo;
        this.assembler = assembler;
    }

    @PostMapping(path="/add")
    public @ResponseBody ResponseEntity<?> addNewUser(@RequestParam String name) {
        User u = new User();
        u.setName(name);
        //TODO: do in modelcreator
        EntityModel<User> model = EntityModel.of(repo.save(u),
                linkTo(methodOn(DatabaseController.class).findUserByID(u.getID())).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).getAllUsers()).withRel("users")
        );

        //Returns a model of the created post/object, including HTTP code 201 ("Created")
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping(path="/users")
    public @ResponseBody CollectionModel<EntityModel<User>> getAllUsers(){
        //TODO: do in modelcreator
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
