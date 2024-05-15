package se.korgoran.db;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.lang.NonNull;
import org.springframework.lang.NonNullApi;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RunnerModelAssembler implements RepresentationModelAssembler<Runner, EntityModel<Runner>> {

    @Override
    public EntityModel<Runner> toModel(Runner runner){
        return EntityModel.of(runner,
                linkTo(methodOn(DatabaseController.class).findRunnerByID(runner.getPatchNumber())).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).getUsersFollowingRunner(runner.getPatchNumber())).withRel("Users following"),
                linkTo(methodOn(DatabaseController.class).getAllRunners()).withRel("All runners")
        );
    }

}
