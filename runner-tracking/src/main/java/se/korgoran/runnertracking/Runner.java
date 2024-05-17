package se.korgoran.runnertracking;


import jakarta.persistence.*;
import org.springframework.core.serializer.Serializer;

import java.io.Serializable;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
public class Runner implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer runnerID;

    private String name;

    private int lastCheckpoint;

    //Could be Durations, but what will get stored on the DB is currently ambiguous;
    @ElementCollection
    private List<Long> checkpointTimes;

    public Runner()
    {
        name = "unknown runner";
        checkpointTimes = new ArrayList<>(RunnerTracker.CHECKPOINT_COUNT);
    }

    @Override
    public int hashCode() {
        return Objects.hash(runnerID);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (obj instanceof Runner)
        {
            Runner runner = (Runner) obj;
            return this.runnerID == runner.runnerID;
        }
        if(obj instanceof Integer) {
            return runnerID == ((Integer)obj).intValue();
        }
        return false;

    }
}
