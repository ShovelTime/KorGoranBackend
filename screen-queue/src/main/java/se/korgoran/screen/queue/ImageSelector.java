package se.korgoran.screen.queue;

import it.unimi.dsi.util.XoRoShiRo128PlusRandom;
import se.korgoran.helper.DBPicture;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;

public class ImageSelector extends Thread {

    public static final int DEFAULT_IMAGES_STARTING_AMOUNT = 5;
    public static final int SECONDS_DELAY = 5;
    public static final int RNG_FACTOR = 10; //range of value to generate for Sponsor RNG, 10=10%, 2 = 50%....
    private static final ArrayList<DBPicture> defaultImages = new ArrayList<>(DEFAULT_IMAGES_STARTING_AMOUNT);

    private final int checkpointID;

    //Will either be -1 if the random sponsor image replacement is enabled,
    private final boolean rngSponsor;

    private final Map<Integer, List<DBPicture>> candidateRunners = Collections.synchronizedMap(new HashMap<>());
    private final List<Integer> runnerList = Collections.synchronizedList(new ArrayList<>());

    private final LinkedBlockingQueue<ImageDisplayReport> displayEventQueue;

    private final List<ScreenQueueWebsocketHandler> checkpointScreens = Collections.synchronizedList(new ArrayList<>());

    //This funny RNG engine is used for its speed and suprisingly good value distribution, mostly speed though.
    private final XoRoShiRo128PlusRandom random = new XoRoShiRo128PlusRandom();

    public ImageSelector(LinkedBlockingQueue<ImageDisplayReport> displayEventQueue, int checkpointID, boolean rngSponsor) {
        this.checkpointID = checkpointID;
        this.displayEventQueue = displayEventQueue;
        this.rngSponsor = rngSponsor;
    }

    public static synchronized void setDefaultImages(List<DBPicture> images)
    {
        defaultImages.clear();
        defaultImages.addAll(images);
    }

    private static synchronized DBPicture getDefaultImage(int index) {
        if(defaultImages.isEmpty()) return null; // No sponsor for you! >:(.
        if(index < defaultImages.size() && index >= 0) return defaultImages.get(index);
        return defaultImages.get(0); //failsafe if index is in wrong range.

    }

    private static synchronized int getDefaultImageCount() {
        return defaultImages.size();
    }


    @Override
    public void run() {

        while (true) {
            try {
                Thread.sleep(SECONDS_DELAY * 1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            //System.out.println("Image selector " + checkpointID + " running iteration");
            if(getScreenCount() < 1) continue;
            DBPicture[] selected = selectImages();
            if(selected == null || selected.length == 0) continue; // rip

            List<DisplayedImage> displayReport = new ArrayList<>(selected.length);

            synchronized (checkpointScreens) {
                //send to screen
                //Math.min here incase a checkpoint screen got removed in between processing.
                for (int i = 0; i < Math.min(checkpointScreens.size() , selected.length); i++) {
                    try
                    {
                        DBPicture picture = selected[i];
                        checkpointScreens.get(i).send(picture);
                        if(picture.getRunnerID() != -1 && !picture.getUserID().equals("DEFAULT")) // dont report sponsor pictures.
                        {
                            displayReport.add(new DisplayedImage(checkpointID, picture));
                        }
                    }
                    catch (NullPointerException e) // only place this could happen is at picture, even though this should normally happen
                    {
                        System.err.println("Null pointer at Selector " + checkpointID + " !\n" + e.getMessage());
                    }
                    catch (IOException e)
                    {
                        System.err.println("Websocket session encountered an IO problem! \n " + e.getMessage());
                        continue;
                        //If the channel died, just ignore and continue, it should get removed eventually.
                    }
                    catch (Exception e) {
                        System.err.println("Websocket session gave us an expected error! \n" + e.getMessage());
                    }
                }
            }
            if(!displayReport.isEmpty())
            {
                ImageDisplayReport report = new ImageDisplayReport(displayReport);
                displayEventQueue.offer(report);
            }

            runnerList.clear();
            candidateRunners.clear();

        }


    }

    public DBPicture[] selectImages()
    {
        int screenCount = getScreenCount();
        if(screenCount == 0) return null;
        if(runnerList.isEmpty() && getDefaultImageCount() <= 0) return null;//We aint got shit to display, time to leave;

        DBPicture[] selected = new DBPicture[screenCount];
        int[] runnerAlloc = new int[screenCount];

        ArrayList<Integer> candidates = new ArrayList<>(runnerList);



        for(int i = 0; i < runnerAlloc.length; i++)
        {
            int selectedID;
            if(candidates.isEmpty() || (rngSponsor && random.nextInt(RNG_FACTOR) == 0) )
            {
                selectedID = -1;
            }
            else
            {
                int index = random.nextInt(candidates.size());
                selectedID = candidates.get(index);
                candidates.remove(index);
                if(candidates.isEmpty() && getDefaultImageCount() <= 0) // if we have no sponsor images, reroll for runners again.
                {
                    candidates.addAll(runnerList);
                }

            }
            runnerAlloc[i] = selectedID;
        }
        synchronized (candidateRunners) {
            for (int i = 0; i < selected.length; i++) {
                int selectedID = runnerAlloc[i];
                if (selectedID < 0) {
                    selected[i] = getDefaultImage(random.nextInt(getDefaultImageCount()));
                }
                else
                {
                    List<DBPicture> list = candidateRunners.get(selectedID);
                    if(list == null || list.isEmpty())
                    {
                        System.out.println("Image selector " + checkpointID + " somehow hit a null or an empty list for  runner " + selectedID + "!\n" + candidateRunners);
                        continue; // this should NEVER be null or empty, but me do be stoopid sometimes so here it is.
                    }
                    selected[i] = list.get(random.nextInt(list.size()));
                }
            }
        }

        return selected;
    }

    public void addCandidate(int runnerId, DBPicture image)
    {
        System.out.println("candidate added at Selector " + checkpointID + " for runner " + runnerId);
        List<DBPicture> result;
        synchronized (this.candidateRunners) {
            List<DBPicture> list = candidateRunners.getOrDefault(runnerId, new ArrayList<>());
            list.add(image);
            result = candidateRunners.putIfAbsent(runnerId, list);

            if (result == null) // runner did not exist in map yet.
            {
                runnerList.add(runnerId);
            }
        }
    }

    public int getCandidateAmount()
    {
        synchronized (this.candidateRunners)
        {
            return candidateRunners.size();
        }
    }

    public void registerScreen(ScreenQueueWebsocketHandler handler)
    {
        synchronized (checkpointScreens)
        {
            checkpointScreens.add(handler);
        }
        System.out.println("Screen added to Checkpoint" + checkpointID);
    }

    public void removeScreen(ScreenQueueWebsocketHandler handler)
    {
        synchronized (checkpointScreens)
        {
            if(!checkpointScreens.contains(handler)) return;
            checkpointScreens.remove(handler);
        }
        System.out.println("Screen removed from Checkpoint" + checkpointID);
    }


    public int getScreenCount()
    {
        return checkpointScreens.size();
    }
}
