package se.korgoran.db;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


//https://spring.io/guides/tutorials/rest

@Controller
@RequestMapping(path="/db")
public class DatabaseController {

    private final UserRepository userRepository;
    private final RunnerRepository runnerRepository;
    private final UserModelAssembler userModelAssembler;
    private final RunnerModelAssembler runnerModelAssembler;

    DatabaseController(UserRepository userRepository, RunnerRepository runnerRepository, UserModelAssembler userModelAssembler, RunnerModelAssembler runnerModelAssembler){
        this.userRepository = userRepository;
        this.runnerRepository = runnerRepository;
        this.userModelAssembler = userModelAssembler;
        this.runnerModelAssembler = runnerModelAssembler;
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
    public @ResponseBody EntityModel<User> findUserByID(@PathVariable Integer id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id));

        //RESTful linking
        return userModelAssembler.toModel(user);
    }

    @DeleteMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<?> deleteUser(@PathVariable Integer id){
        userRepository.deleteById(id);

        return ResponseEntity.noContent().build();

    }

    @PutMapping(path = "/users/{id}")
    public @ResponseBody ResponseEntity<?> updateUser(@RequestBody User updateToUser, @PathVariable Integer id){
        User u = userRepository.findById(id)
                .map(user -> {
                    user.setName(updateToUser.getName());
                    return userRepository.save(user);
            }).orElseGet(() -> {
                updateToUser.setID(id);
                return userRepository.save(updateToUser);
            });
        EntityModel<User> model = userModelAssembler.toModel(u);

        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);

    }

    // RUNNER ---------------------------------------------------------------------------------------------------------

    @PostMapping(path="/runners")
    public @ResponseBody ResponseEntity<?> addNewRunner(@RequestBody Runner newRunner){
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
        Runner runner = runnerRepository.findById(id).orElseThrow(() -> new IdNotFoundException(id));
        return runnerModelAssembler.toModel(runner);
    }




    // USER & RUNNERS ---------------------------------------------------------------------------------------------------------

    @PostMapping(path="/users/{id}/followed-runners/")
    public @ResponseBody ResponseEntity<EntityModel<Runner>> addRunnerToUser(@PathVariable Integer id, @RequestBody Runner runnerToAdd){
        //TODO: infinite recursion? whaddup

        Runner runnerAdded = userRepository.findById(id).map(user -> {
            Integer runID = runnerToAdd.getID();
            //Runner exists
            if (runID != null){
                Runner alreadyCreatedRunner = runnerRepository.findById(runID).orElseThrow(() -> new IdNotFoundException(runID));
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

    /*
    @PostMapping("/tutorials/{tutorialId}/tags")
  public ResponseEntity<Tag> addTag(@PathVariable(value = "tutorialId") Long tutorialId, @RequestBody Tag tagRequest) {
    Tag tag = tutorialRepository.findById(tutorialId).map(tutorial -> {
      long tagId = tagRequest.getId();

      // tag is existed
      if (tagId != 0L) {
        Tag _tag = tagRepository.findById(tagId)
            .orElseThrow(() -> new ResourceNotFoundException("Not found Tag with id = " + tagId));
        tutorial.addTag(_tag);
        tutorialRepository.save(tutorial);
        return _tag;
      }

      // add and create new Tag
      tutorial.addTag(tagRequest);
      return tagRepository.save(tagRequest);
    }).orElseThrow(() -> new ResourceNotFoundException("Not found Tutorial with id = " + tutorialId));

    return new ResponseEntity<>(tag, HttpStatus.CREATED);

    */

    /*
    @GetMapping(path="/users/{id}/followed-runners")
    public @ResponseBody CollectionModel<EntityModel<Runner>> getFollowedRunners(@PathVariable Integer userID){

    }
*/
}
