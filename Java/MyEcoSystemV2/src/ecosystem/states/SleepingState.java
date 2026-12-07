package ecosystem.states;

import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.entities.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * State Pattern.
 * Represents a sleeping state where the entity rests, gains energy, and does not move or eat.
 */
public class SleepingState implements EntityState {

    private static final int SLEEP_DURATION = 5;
    private int remainingActions;

    /**
     * Creates a sleeping state with a fixed duration.
     */
    public SleepingState() {
        this.remainingActions = SLEEP_DURATION;
    }

    /**
     * Performs sleeping behavior by restoring energy and reducing the remaining sleep duration.
     *
     * @param entity living entity that performs the action
     * @param environment simulation environment
     * @return empty command list because sleeping entities do not move or eat
     */
    @Override
    public List<SimulationCommand> doAction(LivingEntity entity, Environment environment) {
        List<SimulationCommand> commands = new ArrayList<>();

        entity.gainEnergy(3);
        remainingActions--;

        environment.logEvent(entity.getClass().getSimpleName()
                + " is sleeping. Remaining sleep actions: "
                + remainingActions);

        if (remainingActions <= 0) {
            entity.setCurrentState(new IdleState());
            environment.logEvent(entity.getClass().getSimpleName() + " returned to IdleState");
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
        return "SleepingState";
    }

    /**
     * Checks whether reproduction is allowed in sleeping state.
     *
     * @return false because sleeping entities cannot reproduce
     */
    @Override
    public boolean allowsReproduction() {
        return false;
    }
}
