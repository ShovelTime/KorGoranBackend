package se.korgoran.db;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import se.korgoran.helper.Runner;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RunnerModelAssembler implements RepresentationModelAssembler<Runner, EntityModel<Runner>> {
    @Autowired
    private Environment env;
    @Override
    public EntityModel<Runner> toModel(Runner runner){
        String key = env.getProperty("AUTH_KEY");

        return EntityModel.of(runner,
                linkTo(methodOn(DatabaseController.class).findRunnerByID(runner.getPatchNumber(), key)).withSelfRel(),
                linkTo(methodOn(DatabaseController.class).getUsersFollowingRunner(runner.getPatchNumber(), key)).withRel("Users following"),
                linkTo(methodOn(DatabaseController.class).getAllRunners(key)).withRel("All runners")
        );
    }

}
