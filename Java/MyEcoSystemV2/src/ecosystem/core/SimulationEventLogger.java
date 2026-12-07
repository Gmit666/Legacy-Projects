package ecosystem.core;

/**
 * Receives event messages produced by the simulation model.
 */
public interface SimulationEventLogger {
    void logEvent(String message);
}
