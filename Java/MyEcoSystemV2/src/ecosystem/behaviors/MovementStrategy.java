package ecosystem.behaviors;

import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.entities.animals.Animal;

/**
 * Defines how animal movement commands are created.
 */
public interface MovementStrategy {
    SimulationCommand createMoveCommand(Animal animal, Environment environment);
}
