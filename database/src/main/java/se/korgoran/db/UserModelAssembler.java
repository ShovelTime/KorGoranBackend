package se.korgoran.db;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import se.korgoran.helper.User;

/** Assembles a user-object into an EntityModel representation to be used in RESTful communication**/
@Component
public class UserModelAssembler implements RepresentationModelAssembler<User, EntityModel<User>> {
    @Autowired
    private Environment env;
    @Override
    public EntityModel<User> toModel(User user) {
        String key = env.getProperty("AUTH_KEY");
        return EntityModel.of(user,
                linkTo(methodOn(DatabaseController.class).findUserByID(user.getUserId(), key)).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).getRunnersFollowedByUser(user.getUserId(), key)).withRel("Followed runners"),
                linkTo(methodOn(DatabaseController.class).getAllUsers(key)).withRel("All users")
        );
    }



}
