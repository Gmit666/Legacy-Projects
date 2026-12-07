package ecosystem.behaviors;

import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.entities.animals.Animal;

/**
 * Defines how animal eating commands are created.
 */
public interface FeedingBehavior {
    SimulationCommand createEatCommand(Animal animal, Environment environment);
}
