package se.korgoran.db;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

/** Assembles a user-object into an EntityModel representation to be used in RESTful communication**/
@Component
public class UserModelAssembler implements RepresentationModelAssembler<User, EntityModel<User>> {

    @Override
    public EntityModel<User> toModel(User user) {
        return EntityModel.of(user,
                linkTo(methodOn(DatabaseController.class).findUserByID(user.getUserId())).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).getRunnersFollowedByUser(user.getUserId())).withRel("Followed runners"),
                linkTo(methodOn(DatabaseController.class).getAllUsers()).withRel("All users")
        );
    }



}
