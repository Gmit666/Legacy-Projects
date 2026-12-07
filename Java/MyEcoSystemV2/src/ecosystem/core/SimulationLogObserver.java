package ecosystem.core;

/**
 * Receives formatted log messages from the simulation logger.
 */
public interface SimulationLogObserver {
    void onLogMessage(String message);
}
