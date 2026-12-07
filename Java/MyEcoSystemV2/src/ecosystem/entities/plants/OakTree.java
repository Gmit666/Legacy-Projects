package ecosystem.entities.plants;

import ecosystem.commands.ReproduceCommand;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;

/**
 * Represents a tree plant that can grow and reproduce nearby.
 */
public class OakTree extends Plant {

    /**
     * Creates a new OakTree instance.
     */
    public OakTree() {
        super('T', 120, 2, 0.05);
    }

    @Override
    protected SimulationCommand createReproduceCommand(Environment environment) {
        Position newPosition = getNearbyPosition(environment, 1, 1);

        if (newPosition == null) {
            return null;
        }

        OakTree newTree = new OakTree();
        newTree.setPosition(newPosition);

        return new ReproduceCommand(this, newTree);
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
