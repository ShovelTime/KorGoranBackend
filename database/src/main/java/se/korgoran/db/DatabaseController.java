package se.korgoran.db;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import java.util.List;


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

    @PostMapping(path="/users")
    public @ResponseBody ResponseEntity<?> addNewUser(@RequestBody User newUser) {
        EntityModel<User> model = assembler.toModel(repo.save(newUser));

        //Returns a model of the created post/object, including HTTP code 201 ("Created")
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping(path="/users")
    public @ResponseBody CollectionModel<EntityModel<User>> getAllUsers(){

        List<EntityModel<User>> users = repo.findAll().stream().map(assembler::toModel).toList();

        return CollectionModel.of(users, linkTo(methodOn(DatabaseController.class).getAllUsers()).withSelfRel());
    }

    @GetMapping(path="/users/{id}")
    public @ResponseBody EntityModel<User> findUserByID(@PathVariable Integer id) {
        User user = repo.findById(id).orElseThrow(() -> new IdNotFoundException(id));

        //RESTful linking
        return assembler.toModel(user);
    }

    @DeleteMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<?> deleteUser(@PathVariable Integer id){
        repo.deleteById(id);

        return ResponseEntity.noContent().build();

    }

    @PutMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<?> updateUser(@RequestBody User updateToUser, @PathVariable Integer id){
        User u = repo.findById(id)
                .map(user -> {
                    user.setName(updateToUser.getName());
                    return repo.save(user);
            }).orElseGet(() -> {
                updateToUser.setID(id);
                return repo.save(updateToUser);
            });
        EntityModel<User> model = assembler.toModel(u);

        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);

    }

}
