package ecosystem.commands;

/**
 * Accepts simulation commands for queued execution.
 */
public interface CommandSubmitter {
    void submitCommand(SimulationCommand command);
}
