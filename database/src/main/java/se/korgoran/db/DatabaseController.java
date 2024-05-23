package se.korgoran.db;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import java.util.List;


@Controller
//@RequestMapping(path="/db")
@RequestMapping("/")
public class DatabaseController {

    //TODO: vilket tillvägagångsätt ska användas, ta emot requests med objekt i body:n eller i URL?

    private final UserRepository userRepository;
    private final RunnerRepository runnerRepository;

    private final UserFollowedRunnerRepository ufrRepository;

    private UserModelAssembler userModelAssembler;
    @Autowired
    private RunnerModelAssembler runnerModelAssembler;
    @Autowired
    private UserFollowedRunnerModelAssembler ufrModelAssembler;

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
    public @ResponseBody ResponseEntity<EntityModel<User>> addNewUser(@RequestBody User newUser) {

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
    public @ResponseBody ResponseEntity<EntityModel<User>> findUserByID(@PathVariable String id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id));
        return ResponseEntity.ok(userModelAssembler.toModel(user));
    }

    @DeleteMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<Object> deleteUser(@PathVariable String id){
        //TODO: Implement better response, see followedrunnerdelete response
        User u = userRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id));
        userRepository.save(u);
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    //TODO: kolla upp här, ska man kunna uppdatera ID?
    @PutMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<EntityModel<User>> updateUser(@RequestBody User updateToUser, @PathVariable String id){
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
    public @ResponseBody ResponseEntity<EntityModel<Runner>> findRunnerByID(@PathVariable Integer id) {
        Runner runner = runnerRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id.toString()));
        return ResponseEntity.ok(runnerModelAssembler.toModel(runner));
    }

    @PutMapping(path = "/runners/{id}")
    public @ResponseBody ResponseEntity<EntityModel<Runner>> updateRunnerOwnName(@PathVariable Integer id, @RequestParam String newName) {
        Runner r = runnerRepository.findById(id).map(runner -> {
            runner.setName(newName);
            return runnerRepository.save(runner);
        }).orElseThrow(() -> new IdNotFoundException(id.toString()));

        return ResponseEntity.ok(runnerModelAssembler.toModel(r));

    }
    //TODO: delete runner?



    // USER & RUNNERS ---------------------------------------------------------------------------------------------------------
    @PutMapping(path= "/users/{userId}/followed-runners/{runnerPatchNumber}")
    public @ResponseBody ResponseEntity<EntityModel<UserFollowedRunner>> addRunnerToUser(@PathVariable String userId, @PathVariable Integer runnerPatchNumber, @RequestParam String name){
        UserFollowedRunner ufr = ufrRepository.findByUser_UserIdAndRunner_PatchNumber(userId, runnerPatchNumber)
                .map(follow -> {
                    follow.setUserSetRunnerName(name);
                    return ufrRepository.save(follow);
                }).orElseGet(() -> {
                    User u = userRepository.findById(userId).orElseThrow(() -> new IdNotFoundException(userId));
                    Runner r = runnerRepository.findById(runnerPatchNumber).orElseThrow(() -> new IdNotFoundException(runnerPatchNumber.toString()));
                    return ufrRepository.save(new UserFollowedRunner(u, r, name));
                });
        EntityModel<UserFollowedRunner> model = ufrModelAssembler.toModel(ufr);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping(path = "users/{userId}/followed-runners/{runnerPatchNumber}")
    public @ResponseBody ResponseEntity<EntityModel<UserFollowedRunner>> getFollowedRunner(@PathVariable String userId, @PathVariable Integer runnerPatchNumber){
        UserFollowedRunner ufr = ufrRepository.findByUser_UserIdAndRunner_PatchNumber(userId, runnerPatchNumber).orElseThrow(() -> new NoFoundFollowException(userId, runnerPatchNumber));

        return ResponseEntity.ok(ufrModelAssembler.toModel(ufr));
    }

    @GetMapping(path = "users/{id}/followed-runners")
    public @ResponseBody CollectionModel<EntityModel<UserFollowedRunner>> getRunnersFollowedByUser(@PathVariable String id){
        List<EntityModel<UserFollowedRunner>> models = ufrRepository.findByUser_UserId(id).stream().map(ufrModelAssembler::toModel).toList();
        return CollectionModel.of(models);
    }

    @GetMapping(path = "runners/{id}/users-following")
    public @ResponseBody CollectionModel<EntityModel<UserFollowedRunner>> getUsersFollowingRunner(@PathVariable Integer id){
        List<EntityModel<UserFollowedRunner>> userModels = ufrRepository.findByRunner_PatchNumber(id).stream().map(ufrModelAssembler::toModel).toList();
        return CollectionModel.of(userModels);
    }

    @DeleteMapping(path = "users/{userId}/followed-runners/{patchNumber}")
    public @ResponseBody ResponseEntity<String> deleteFollow(@PathVariable String userId, @PathVariable Integer patchNumber){
        return ufrRepository.findByUser_UserIdAndRunner_PatchNumber(userId, patchNumber)
                .map(follow -> {
                    ufrRepository.delete(follow);
                    return ResponseEntity.ok("The user " + userId + " no longer follows runner with patch " + patchNumber);
                }).orElseThrow(() -> new NoFoundFollowException(userId, patchNumber));
    }


}
