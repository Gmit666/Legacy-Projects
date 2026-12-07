package ecosystem.states;

import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.entities.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * State Pattern.
 * Represents an idle state where the entity moves normally and loses little energy.
 */
public class IdleState implements EntityState {

    /**
     * Performs idle behavior by losing a small amount of energy and moving normally.
     *
     * @param entity living entity that performs the action
     * @param environment simulation environment
     * @return commands created by the idle state
     */
    @Override
    public List<SimulationCommand> doAction(LivingEntity entity, Environment environment) {
        List<SimulationCommand> commands = new ArrayList<>();

        entity.loseEnergy(1);

        if (!entity.getAlive()) {
            environment.logEvent(entity.getClass().getSimpleName() + " died while idle");
            return commands;
        }

        if (entity.reachedSleepingArea(environment)) {
            entity.setCurrentState(new SleepingState());
            environment.logEvent(entity.getClass().getSimpleName() + " entered SleepingState");
            return commands;
        }

        if (entity.getEnergyPercentage() < 0.30) {
            entity.setCurrentState(new HungryState());
            environment.logEvent(entity.getClass().getSimpleName() + " entered HungryState");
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
        return "IdleState";
    }

    /**
     * Checks whether reproduction is allowed in idle state.
     *
     * @return true because idle entities may reproduce
     */
    @Override
    public boolean allowsReproduction() {
        return true;
    }
}
