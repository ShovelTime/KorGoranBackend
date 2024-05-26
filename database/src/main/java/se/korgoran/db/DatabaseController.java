package se.korgoran.db;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.hateoas.IanaLinkRelations;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import se.korgoran.helper.*;


import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.util.List;
import java.util.Optional;


@Controller
@Configuration
@RequestMapping(path="/db")
@EnableJpaRepositories(basePackages = "se.korgoran.helper")
@EntityScan(basePackages = "se.korgoran.helper")
public class DatabaseController {

    //TODO: vilket tillvägagångsätt ska användas, ta emot requests med objekt i body:n eller i URL?

    @Autowired
    private Environment env;

    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final RunnerRepository runnerRepository;
    @Autowired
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
    @PostMapping(path="/users/{id}")
    public @ResponseBody ResponseEntity<EntityModel<User>> addNewUser(
            @PathVariable String id,
            @RequestParam String name,
            @RequestHeader("Authorization") String key) {

        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            throw new AlreadyCreatedException(id);
        }
        EntityModel<User> model = userModelAssembler.toModel(userRepository.save(new User(id, name)));
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping(path="/users")
    public @ResponseBody ResponseEntity<CollectionModel<EntityModel<User>>> getAllUsers(@RequestHeader("Authorization") String key){
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        List<EntityModel<User>> users = userRepository.findAll().stream().map(userModelAssembler::toModel).toList();
        return ResponseEntity.ok(CollectionModel.of(users, linkTo(methodOn(DatabaseController.class).getAllUsers(key)).withSelfRel()));
    }

    @GetMapping(path="/users/{id}")
    public @ResponseBody ResponseEntity<EntityModel<User>> findUserByID(@PathVariable String id, @RequestHeader("Authorization") String key) {
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        User user = userRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id));
        return ResponseEntity.ok(userModelAssembler.toModel(user));
    }

    @DeleteMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<String> deleteUser(@PathVariable String id,@RequestHeader("Authorization") String key){
        //TODO: Implement better response, see followedrunnerdelete response
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        return userRepository.findById(id)
                .map(user -> {
                    userRepository.delete(user);
                    return ResponseEntity.ok("The user with id " + id + ", " + user.getName() + " was deleted");
                }).orElseThrow(() -> new IdNotFoundException(id));

    }

    @PutMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<EntityModel<User>> updateUser(@PathVariable String id, @RequestParam String name, @RequestHeader("Authorization") String key){
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        User u = userRepository.findById(id)
                .map(user -> {
                    user.setName(name);
                    return userRepository.save(user);
            }).orElseThrow(() -> new IdNotFoundException(id));

        EntityModel<User> model = userModelAssembler.toModel(u);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }


    // RUNNER ---------------------------------------------------------------------------------------------------------

    //TODO: detta borde typ inte finnas, vi är de som ska ha en databas över springare och dess löpNr
    @PostMapping(path="/runners/{id}")
    public @ResponseBody ResponseEntity<EntityModel<Runner>> addNewRunner(@PathVariable Integer id, @RequestParam String name, @RequestHeader("Authorization") String key){
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Optional<Runner> run = runnerRepository.findById(id);
        if (run.isPresent()){
            throw new AlreadyCreatedException(id.toString());
        }

        EntityModel<Runner> model = runnerModelAssembler.toModel(runnerRepository.save(new Runner(id, name)));
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @GetMapping(path="/runners")
    public @ResponseBody ResponseEntity<CollectionModel<EntityModel<Runner>>> getAllRunners(@RequestHeader("Authorization") String key) {
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        List<EntityModel<Runner>> runners = runnerRepository.findAll().stream().map(runnerModelAssembler::toModel).toList();
        return ResponseEntity.ok(CollectionModel.of(runners, linkTo(methodOn(DatabaseController.class).getAllRunners(key)).withSelfRel()));
    }

    @GetMapping(path="/runners/{id}")
    public @ResponseBody ResponseEntity<EntityModel<Runner>> findRunnerByID(@PathVariable Integer id, @RequestHeader("Authorization") String key) {
        Runner runner = runnerRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id.toString()));
        return ResponseEntity.ok(runnerModelAssembler.toModel(runner));
    }

    @PutMapping(path = "/runners/{id}")
    public @ResponseBody ResponseEntity<EntityModel<Runner>> updateRunnerOwnName(@PathVariable Integer id, @RequestParam String newName, @RequestHeader("Authorization") String key) {
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Runner r = runnerRepository.findById(id).map(runner -> {
            runner.setName(newName);
            return runnerRepository.save(runner);
        }).orElseThrow(() -> new IdNotFoundException(id.toString()));

        return ResponseEntity.ok(runnerModelAssembler.toModel(r));

    }
    //TODO: delete runner?



    // USER & RUNNERS ---------------------------------------------------------------------------------------------------------
    @PutMapping(path= "/users/{userId}/followed-runners/{runnerPatchNumber}")
    public @ResponseBody ResponseEntity<EntityModel<UserFollowedRunner>> addRunnerToUser(@PathVariable String userId, @PathVariable Integer runnerPatchNumber, @RequestParam String name, @RequestHeader("Authorization") String key){
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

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
    public @ResponseBody ResponseEntity<EntityModel<UserFollowedRunner>> getFollowedRunner(@PathVariable String userId, @PathVariable Integer runnerPatchNumber, @RequestHeader("Authorization") String key){
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        UserFollowedRunner ufr = ufrRepository.findByUser_UserIdAndRunner_PatchNumber(userId, runnerPatchNumber).orElseThrow(() -> new NoFoundFollowException(userId, runnerPatchNumber));

        return ResponseEntity.ok(ufrModelAssembler.toModel(ufr));
    }

    @GetMapping(path = "users/{id}/followed-runners")
    public @ResponseBody ResponseEntity<CollectionModel<EntityModel<UserFollowedRunner>>> getRunnersFollowedByUser(@PathVariable String id, @RequestHeader("Authorization") String key){
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        List<EntityModel<UserFollowedRunner>> models = ufrRepository.findByUser_UserId(id).stream().map(ufrModelAssembler::toModel).toList();
        return ResponseEntity.ok(CollectionModel.of(models));
    }

    @GetMapping(path = "runners/{id}/users-following")
    public @ResponseBody ResponseEntity<CollectionModel<EntityModel<UserFollowedRunner>>> getUsersFollowingRunner(@PathVariable Integer id, @RequestHeader("Authorization") String key){
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        List<EntityModel<UserFollowedRunner>> userModels = ufrRepository.findByRunner_PatchNumber(id).stream().map(ufrModelAssembler::toModel).toList();
        return ResponseEntity.ok(CollectionModel.of(userModels));
    }

    @DeleteMapping(path = "users/{userId}/followed-runners/{patchNumber}")
    public @ResponseBody ResponseEntity<String> deleteFollow(@PathVariable String userId, @PathVariable Integer patchNumber, @RequestHeader("Authorization") String key){
        if (!checkAuth(key))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        return ufrRepository.findByUser_UserIdAndRunner_PatchNumber(userId, patchNumber)
                .map(follow -> {
                    ufrRepository.delete(follow);
                    return ResponseEntity.ok("The user " + userId + " no longer follows runner with patch " + patchNumber);
                }).orElseThrow(() -> new NoFoundFollowException(userId, patchNumber));
    }

    private boolean checkAuth(String pass){
        return pass.equals(env.getProperty("AUTH_KEY"));
    }


}
