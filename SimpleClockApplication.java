import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * Clock class is responsible for maintaining and formatting the current time and date.
 * It uses synchronized methods to ensure thread-safe access to the time data.
 */
class Clock {
    private volatile LocalDateTime currentTime = LocalDateTime.now();

    // Formatter for the required output format: "HH:mm:ss dd-MM-yyyy"
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy");

    /**
     * Method to update the current time with the system clock.
     */
    public synchronized void updateTime() {
        currentTime = LocalDateTime.now();
    }

    /**
     * Method to get the current time formatted as a String.
     * @return The formatted current time and date string.
     */
    public synchronized String getFormattedTime() {
        return currentTime.format(FORMATTER);
    }
}

/**
 * Thread responsible for updating the time in the Clock object.
 * This acts as the background updating thread.
 */
class ClockUpdateThread extends Thread {
    private final Clock clock;

    public ClockUpdateThread(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            clock.updateTime();
            try {
                TimeUnit.SECONDS.sleep(1); // update every second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // preserve interrupt status
                break;
            }
        }
    }
}

/**
 * Thread responsible for printing the current time from the Clock object to the console.
 * This acts as the clock display thread.
 */
class ClockDisplayThread extends Thread {
    private final Clock clock;

    public ClockDisplayThread(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            System.out.println("Current Time: " + clock.getFormattedTime());
            try {
                TimeUnit.SECONDS.sleep(1); // display every second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}

/**
 * Main class to demonstrate the Simple Clock Application using multithreading.
 * This class sets the required thread priorities.
 */
public class SimpleClockApplication {

    public static void main(String[] args) {
        System.out.println("--- Simple Clock Application Started ---");

        Clock clock = new Clock();

        ClockUpdateThread updateThread = new ClockUpdateThread(clock);
        ClockDisplayThread displayThread = new ClockDisplayThread(clock);

        // Set thread priorities
        displayThread.setPriority(Thread.MAX_PRIORITY); // Priority 10
        updateThread.setPriority(Thread.MIN_PRIORITY);  // Priority 1

        System.out.println("Display Thread Priority: " + displayThread.getPriority() + " (MAX_PRIORITY)");
        System.out.println("Update Thread Priority: " + updateThread.getPriority() + " (MIN_PRIORITY)");

        // Start the threads
        updateThread.start();
        displayThread.start();

        // Run the clock for a limited time (e.g., 10 seconds) for demonstration purposes
        try {
            System.out.println("\nClock running for 10 seconds...");
            TimeUnit.SECONDS.sleep(10);
        } catch (InterruptedException e) {
            System.err.println("Main thread interrupted.");
        } finally {
            // Stop the threads gracefully after the simulation
            updateThread.interrupt();
            displayThread.interrupt();
            System.out.println("--- Clock Application Finished ---");
        }
    }
}
