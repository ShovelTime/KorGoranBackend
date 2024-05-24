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
    private Integer patchNumber;

    private Integer runnerID;

    private String name;

    private int lastCheckpoint;

    private boolean beenShownImage;

    //Could be Durations, but what will get stored on the DB is currently ambiguous;
    @ElementCollection
    private List<Long> checkpointTimes;

    public Runner()
    {
        name = "unknown runner";
        checkpointTimes = new ArrayList<>(RunnerTracker.CHECKPOINT_COUNT);
        beenShownImage = false;
    }

    public Runner(int patchNumber){
        runnerID = patchNumber;
        name = "Runner " + patchNumber;
        checkpointTimes = new ArrayList<>(RunnerTracker.CHECKPOINT_COUNT);
        beenShownImage = false;
    }

    public void setBeenShownImage(Boolean beenShownImage){
        this.beenShownImage = beenShownImage;
    }

    public boolean getBeenShownImage(){
        return beenShownImage;
    }

    @Override
    public int hashCode() {
        return Objects.hash(patchNumber);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (obj instanceof Runner)
        {
            Runner runner = (Runner) obj;
            return this.patchNumber == runner.patchNumber;
        }
        if(obj instanceof Integer) {
            return patchNumber == ((Integer)obj).intValue();
        }
        return false;

    }
}
