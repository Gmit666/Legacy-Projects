package ecosystem.states;

import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.entities.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * State Pattern.
 * Represents a hungry state where the entity loses more energy and prioritizes food.
 */
public class HungryState implements EntityState {

    /**
     * Performs hungry behavior by trying to eat first and moving if no food is available.
     *
     * @param entity living entity that performs the action
     * @param environment simulation environment
     * @return commands created by the hungry state
     */
    @Override
    public List<SimulationCommand> doAction(LivingEntity entity, Environment environment) {
        List<SimulationCommand> commands = new ArrayList<>();

        entity.loseEnergy(5);

        if (!entity.getAlive()) {
            environment.logEvent(entity.getClass().getSimpleName() + " died from hunger");
            return commands;
        }

        if (entity.reachedSleepingArea(environment)) {
            entity.setCurrentState(new SleepingState());
            environment.logEvent(entity.getClass().getSimpleName() + " entered SleepingState");
            return commands;
        }

        if (entity.getEnergyPercentage() > 0.80) {
            entity.setCurrentState(new IdleState());
            environment.logEvent(entity.getClass().getSimpleName() + " entered IdleState");
            return commands;
        }

        SimulationCommand eatCommand = entity.createFeedingCommand(environment);

        if (eatCommand != null) {
            commands.add(eatCommand);
            return commands;
        }

        SimulationCommand moveCommand = entity.createMovementCommand(environment);

        if (moveCommand != null) {
            commands.add(moveCommand);
        }

        return commands;
    }

    /**
     * Returns the state name.
     *
     * @return state name
     */
    @Override
    public String getName() {
        return "HungryState";
    }

    /**
     * Checks whether reproduction is allowed in hungry state.
     *
     * @return false because hungry entities should focus on food
     */
    @Override
    public boolean allowsReproduction() {
        return false;
    }
}
