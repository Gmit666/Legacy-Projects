package ecosystem.core;

import javax.swing.SwingUtilities;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores and publishes simulation log messages to registered observers.
 */
public class SimulationLogger {

    private final List<SimulationLogObserver> observers;

    /**
     * Creates a new SimulationLogger instance.
     */
    public SimulationLogger() {
        this.observers = new ArrayList<>();
    }

    /**
     * Registers an observer.
     * @param observer value used by this operation
     */
    public synchronized void addObserver(SimulationLogObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer.
     * @param observer value used by this operation
     */
    public synchronized void removeObserver(SimulationLogObserver observer) {
        observers.remove(observer);
    }

    /**
     * Writes a simulation log message.
     * @param message value used by this operation
     */
    public void log(String message) {
        String formattedMessage = "[" + LocalTime.now().withNano(0) + "] " + message;
        System.out.println(formattedMessage);
        notifyObservers(formattedMessage);
    }

    private void notifyObservers(String message) {
        List<SimulationLogObserver> snapshot;

        synchronized (this) {
            snapshot = new ArrayList<>(observers);
        }

        Runnable task = () -> {
            for (SimulationLogObserver observer : snapshot) {
                observer.onLogMessage(message);
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }
}
