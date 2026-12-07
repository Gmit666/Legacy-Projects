package ecosystem.behaviors;

import ecosystem.commands.MoveCommand;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.animals.Animal;
import ecosystem.interfaces.EdibleByCarnivore;

import java.util.List;

/**
 * Creates movement commands that move an animal away from threats.
 */
public class EscapeMovement implements MovementStrategy {

    private final RandomMovement fallbackMovement;

    /**
     * Creates a new EscapeMovement instance.
     */
    public EscapeMovement() {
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
        AbstractEntity threat = findNearestThreat(animal, nearby);

        if (threat == null || threat.getPosition() == null) {
            return fallbackMovement.createMoveCommand(animal, environment);
        }

        Position destination = getStepAway(animal.getPosition(), threat.getPosition());
        return new MoveCommand(animal, destination);
    }

    private AbstractEntity findNearestThreat(Animal animal, List<AbstractEntity> nearby) {
        AbstractEntity nearest = null;
        int minDistance = Integer.MAX_VALUE;

        for (AbstractEntity entity : nearby) {
            if (entity instanceof Animal && !(entity instanceof EdibleByCarnivore)) {
                int distance = animal.getPosition().distanceTo(entity.getPosition());

                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = entity;
                }
            }
        }

        return nearest;
    }

    private Position getStepAway(Position from, Position threat) {
        int rowChange = 0;
        int colChange = 0;

        if (threat.getRow() > from.getRow()) {
            rowChange = -1;
        } else if (threat.getRow() < from.getRow()) {
            rowChange = 1;
        } else if (threat.getCol() > from.getCol()) {
            colChange = -1;
        } else if (threat.getCol() < from.getCol()) {
            colChange = 1;
        }

        return from.move(rowChange, colChange);
    }
}
