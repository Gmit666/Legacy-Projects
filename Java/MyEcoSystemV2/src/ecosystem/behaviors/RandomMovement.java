package ecosystem.behaviors;

import ecosystem.commands.MoveCommand;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.entities.animals.Animal;

import java.util.Random;

/**
 * Creates random movement commands for animals.
 */
public class RandomMovement implements MovementStrategy {

    private final Random random;

    /**
     * Creates a new RandomMovement instance.
     */
    public RandomMovement() {
        this.random = new Random();
    }

    /**
     * Creates a movement command for the given animal.
     * @param animal value used by this operation
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public SimulationCommand createMoveCommand(Animal animal, Environment environment) {
        if (animal == null || animal.getPosition() == null) {
            return null;
        }

        int direction = random.nextInt(4);

        Position current = animal.getPosition();
        Position destination;

        if (direction == 0) {
            destination = current.move(-1, 0);
        } else if (direction == 1) {
            destination = current.move(1, 0);
        } else if (direction == 2) {
            destination = current.move(0, -1);
        } else {
            destination = current.move(0, 1);
        }

        return new MoveCommand(animal, destination);
    }
}
