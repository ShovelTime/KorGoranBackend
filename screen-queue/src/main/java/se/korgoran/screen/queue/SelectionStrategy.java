package se.korgoran.screen.queue;

import java.util.ArrayList;
import java.util.Timer;

public class SelectionStrategy implements Runnable {
    ArrayList<Integer> selectedPicture;
    private Timer timer;
    public static final int SELECTION_DEADLINE_SECONDS = 2; // how long will the selection strategy wait for pictures as part of the selection process;
    @Override
    public void run() {

    }
}
