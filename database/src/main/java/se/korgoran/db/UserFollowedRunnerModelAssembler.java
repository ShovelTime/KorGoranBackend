package se.korgoran.db;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import org.springframework.core.env.Environment;
import se.korgoran.helper.UserFollowedRunner;

@Component
public class UserFollowedRunnerModelAssembler implements RepresentationModelAssembler<UserFollowedRunner, EntityModel<UserFollowedRunner>> {
    @Autowired
    private Environment env;

    @Override
    public EntityModel<UserFollowedRunner> toModel(UserFollowedRunner followed){
        String key = env.getProperty("AUTH_KEY");


        return EntityModel.of(followed,
                linkTo(methodOn(DatabaseController.class).getFollowedRunner(followed.getUser().getUserId(), followed.getRunner().getPatchNumber(), key)).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).findUserByID(followed.getUser().getUserId(), key)).withRel("User"),
                linkTo(methodOn(DatabaseController.class).findRunnerByID(followed.getRunner().getPatchNumber(), key)).withRel("Runner")
        );
    }
}
