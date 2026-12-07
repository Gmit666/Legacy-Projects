package ecosystem.commands;

import ecosystem.core.Environment;

import java.util.List;

/**
 * Creates command objects for an entity action cycle.
 */
public interface CommandActionProvider {
    List<SimulationCommand> createActionCommands(Environment environment);
}
