package se.korgoran.db;
import jakarta.persistence.Id;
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

    private final UserRepository userRepository;
    private final RunnerRepository runnerRepository;

    private final UserFollowedRunnerRepository ufrRepository;
    private final UserModelAssembler userModelAssembler;
    private final RunnerModelAssembler runnerModelAssembler;
    private final UserFollowedRunnerModelAssembler ufrModelAssembler;

    DatabaseController(UserRepository userRepository, RunnerRepository runnerRepository, UserFollowedRunnerRepository ufrRepository, UserModelAssembler userModelAssembler, RunnerModelAssembler runnerModelAssembler, UserFollowedRunnerModelAssembler ufrModelAssembler){
        this.userRepository = userRepository;
        this.runnerRepository = runnerRepository;
        this.ufrRepository = ufrRepository;
        this.userModelAssembler = userModelAssembler;
        this.runnerModelAssembler = runnerModelAssembler;
        this.ufrModelAssembler = ufrModelAssembler;
    }

    // USER ---------------------------------------------------------------------------------------------------
    @PostMapping(path="/users")
    public @ResponseBody ResponseEntity<?> addNewUser(@RequestBody User newUser) {

        EntityModel<User> model = userModelAssembler.toModel(userRepository.save(newUser));

        //Returns a model of the created post/object, including HTTP code 201 ("Created")
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping(path="/users")
    public @ResponseBody CollectionModel<EntityModel<User>> getAllUsers(){

        List<EntityModel<User>> users = userRepository.findAll().stream().map(userModelAssembler::toModel).toList();

        return CollectionModel.of(users, linkTo(methodOn(DatabaseController.class).getAllUsers()).withSelfRel());
    }

    @GetMapping(path="/users/{id}")
    public @ResponseBody EntityModel<User> findUserByID(@PathVariable String id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id));

        //RESTful linking
        return userModelAssembler.toModel(user);
    }

    @DeleteMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<?> deleteUser(@PathVariable String id){
        User u = userRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id));
        //u.setFollowedRunners(null);
        userRepository.save(u);
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    //TODO: kolla upp här, ska man kunna uppdatera ID?
    @PutMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<?> updateUser(@RequestBody User updateToUser, @PathVariable String id){
        User u = userRepository.findById(id)
                .map(user -> {
                    user.setName(updateToUser.getName());
                    return userRepository.save(user);
            }).orElseGet(() -> {
                updateToUser.setUserId(id);
                return userRepository.save(updateToUser);
            });
        EntityModel<User> model = userModelAssembler.toModel(u);

        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);

    }

    // RUNNER ---------------------------------------------------------------------------------------------------------

    //TODO: detta borde typ inte finnas, vi är de som ska ha en databas över springare och dess löpNr
    @PostMapping(path="/runners")
    public @ResponseBody ResponseEntity<EntityModel<Runner>> addNewRunner(@RequestBody Runner newRunner){
        EntityModel<Runner> model = runnerModelAssembler.toModel(runnerRepository.save(newRunner));
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping(path="/runners")
    public @ResponseBody CollectionModel<EntityModel<Runner>> getAllRunners() {
        List<EntityModel<Runner>> runners = runnerRepository.findAll().stream().map(runnerModelAssembler::toModel).toList();
        return CollectionModel.of(runners, linkTo(methodOn(DatabaseController.class).getAllRunners()).withSelfRel());
    }

    @GetMapping(path="/runners/{id}")
    public @ResponseBody EntityModel<Runner> findRunnerByID(@PathVariable Integer id) {
        Runner runner = runnerRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id.toString()));
        return runnerModelAssembler.toModel(runner);
    }

    /* Gammal!
    @DeleteMapping(path = "/runners/{id}")
    public @ResponseBody ResponseEntity<?> deleteRunner(@PathVariable Integer id){
        Runner r = runnerRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id.toString()));

        //Have to remove the runner from the user first to avoid SQL-cascading problems
        List<User> usersFollowing = userRepository.findByFollowedRunners_PatchNumber(r.getPatchNumber());
        for(User u : usersFollowing){
            u.removeFollowedRunner(r);
        }
        r.setUsersFollowing(null);
        runnerRepository.save(r);
        runnerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

     */


    // USER & RUNNERS ---------------------------------------------------------------------------------------------------------

    /* GAMMAL
    @PostMapping(path="/users/{id}/followed-runners")
    public @ResponseBody ResponseEntity<EntityModel<Runner>> addRunnerToUser(@PathVariable String id, @RequestBody Runner runnerToAdd){
        Runner runnerAdded = userRepository.findById(id).map(user -> {
            Integer runID = runnerToAdd.getPatchNumber();
            //Runner exists
            if (runID != null){
                Runner alreadyCreatedRunner = runnerRepository.findById(runID).orElseThrow(() -> new IdNotFoundException(runID.toString()));
                user.addFollowedRunner(alreadyCreatedRunner);
                userRepository.save(user);
                return alreadyCreatedRunner;
            }
            //Runner do not exist
            user.addFollowedRunner(runnerToAdd);
            return runnerRepository.save(runnerToAdd);
        }).orElseThrow(() -> new IdNotFoundException(id));

        EntityModel<Runner> model = runnerModelAssembler.toModel(runnerAdded);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

     */


    @PostMapping(path="/users/{id}/followed-runners/{name}")
    public @ResponseBody ResponseEntity<EntityModel<UserFollowedRunner>> addRunnerToUser(@PathVariable String id, @PathVariable String name, @RequestBody Runner runnerToAdd){
        User u = userRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id));
        Runner r = runnerRepository.findById(runnerToAdd.getPatchNumber()).orElseThrow(() -> new IdNotFoundException(runnerToAdd.getPatchNumber().toString()));
        UserFollowedRunner ufr = ufrRepository.save(new UserFollowedRunner(u, r, name));
        EntityModel<UserFollowedRunner> model = ufrModelAssembler.toModel(ufr);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }




    @GetMapping(path = "users/{id}/followed-runners")
    public @ResponseBody CollectionModel<EntityModel<UserFollowedRunner>> getUsersRunners2(@PathVariable String id){
        List<EntityModel<UserFollowedRunner>> models = ufrRepository.findByUser_UserId(id).stream().map(ufrModelAssembler::toModel).toList();
        return CollectionModel.of(models);
    }

    @GetMapping(path = "runners/{id}/users-following")
    public @ResponseBody CollectionModel<EntityModel<UserFollowedRunner>> getUsersFollowingRunner(@PathVariable Integer id){
        List<EntityModel<UserFollowedRunner>> userModels = ufrRepository.findByRunner_PatchNumber(id).stream().map(ufrModelAssembler::toModel).toList();
        return CollectionModel.of(userModels);
    }


}
