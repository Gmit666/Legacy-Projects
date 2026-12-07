package ecosystem.commands;

import ecosystem.core.Environment;

/**
 * Represents an action that can be executed safely on the environment.
 */
public interface SimulationCommand {
    boolean execute(Environment environment);
    String getDescription();
}
