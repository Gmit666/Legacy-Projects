package ecosystem.behaviors;

import ecosystem.commands.ConsumeCommand;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.animals.Animal;
import ecosystem.interfaces.Consumable;
import ecosystem.interfaces.EdibleByHerbivore;

import java.util.List;

/**
 * Creates eating commands for herbivore animals.
 */
public class HerbivoreBehaviour implements FeedingBehavior {

    /**
     * Creates an eating command for the given animal.
     * @param eater value used by this operation
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public SimulationCommand createEatCommand(Animal eater, Environment environment) {
        if (eater == null) {
            return null;
        }

        List<AbstractEntity> nearby = environment.getNearbyEntities(eater, eater.getVisionRange());

        for (AbstractEntity entity : nearby) {
            if (entity != eater &&
                    entity instanceof EdibleByHerbivore &&
                    entity instanceof Consumable) {

                return new ConsumeCommand(eater, entity);
            }
        }

        return null;
    }
}
