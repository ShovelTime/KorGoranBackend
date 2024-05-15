package se.korgoran.db;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UserFollowedRunnerModelAssembler implements RepresentationModelAssembler<UserFollowedRunner, EntityModel<UserFollowedRunner>> {

    @Override
    public EntityModel<UserFollowedRunner> toModel(UserFollowedRunner followed){
        //TODO: Should return a self-link also. Needs "Find by followID" or something
        //OBSERVERA fel självref

        return EntityModel.of(followed,
                linkTo(methodOn(DatabaseController.class).findUserByID(followed.getUser().getUserId())).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).findUserByID(followed.getUser().getUserId())).withRel("User"),
                linkTo(methodOn(DatabaseController.class).findRunnerByID(followed.getRunner().getPatchNumber())).withRel("Runner")
        );
    }
}
