package ecosystem.behaviors;

import ecosystem.commands.MoveCommand;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.animals.Animal;
import ecosystem.interfaces.Consumable;
import ecosystem.interfaces.EdibleByCarnivore;
import ecosystem.interfaces.EdibleByHerbivore;

import java.util.List;

/**
 * Creates movement commands that move an animal toward nearby food.
 */
public class ChaseMovement implements MovementStrategy {

    private final RandomMovement fallbackMovement;

    /**
     * Creates a new ChaseMovement instance.
     */
    public ChaseMovement() {
        this.fallbackMovement = new RandomMovement();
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

        List<AbstractEntity> nearby = environment.getNearbyEntities(animal, animal.getVisionRange());
        AbstractEntity target = findNearestFood(animal, nearby);

        if (target == null || target.getPosition() == null) {
            return fallbackMovement.createMoveCommand(animal, environment);
        }

        Position destination = getStepToward(animal.getPosition(), target.getPosition());
        return new MoveCommand(animal, destination);
    }

    private AbstractEntity findNearestFood(Animal animal, List<AbstractEntity> nearby) {
        AbstractEntity nearest = null;
        int minDistance = Integer.MAX_VALUE;

        for (AbstractEntity entity : nearby) {
            if (isFood(entity)) {
                int distance = animal.getPosition().distanceTo(entity.getPosition());

                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = entity;
                }
            }
        }

        return nearest;
    }

    private boolean isFood(AbstractEntity entity) {
        if (!(entity instanceof Consumable)) {
            return false;
        }

        return entity instanceof EdibleByCarnivore ||
                entity instanceof EdibleByHerbivore;
    }

    private Position getStepToward(Position from, Position to) {
        int rowChange = 0;
        int colChange = 0;

        if (to.getRow() > from.getRow()) {
            rowChange = 1;
        } else if (to.getRow() < from.getRow()) {
            rowChange = -1;
        } else if (to.getCol() > from.getCol()) {
            colChange = 1;
        } else if (to.getCol() < from.getCol()) {
            colChange = -1;
        }

        return from.move(rowChange, colChange);
    }
}
