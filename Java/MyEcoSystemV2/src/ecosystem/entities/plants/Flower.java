package ecosystem.entities.plants;

import ecosystem.commands.ReproduceCommand;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.interfaces.EdibleByHerbivore;

/**
 * Represents a plant that can be eaten by herbivores and reproduce nearby.
 */
public class Flower extends Plant implements EdibleByHerbivore {

    /**
     * Creates a new Flower instance.
     */
    public Flower() {
        super('F', 70, 5, 0.2);
    }

    @Override
    protected SimulationCommand createReproduceCommand(Environment environment) {
        Position newPosition = getNearbyPosition(environment, 2, 3);

        if (newPosition == null) {
            return null;
        }

        Flower newFlower = new Flower();
        newFlower.setPosition(newPosition);

        return new ReproduceCommand(this, newFlower);
    }

    /**
     * Attempts to reproduce.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean reproduce(Environment environment) {
        SimulationCommand command = createReproduceCommand(environment);

        if (command == null) {
            return false;
        }

        return command.execute(environment);
    }
}
