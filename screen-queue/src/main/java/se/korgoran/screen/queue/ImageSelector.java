package se.korgoran.screen.queue;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.ArrayList;

public class ImageSelector implements Runnable{

    private ArrayList<Integer> runners = new ArrayList<>();
    @Override
    public void run() {
        while(true){
            try {
                Thread.sleep(Duration.of(2, ChronoUnit.SECONDS));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

    }

    public void addRunner(int runnerId)
    {
        runners.add(runnerId);
    }

}
