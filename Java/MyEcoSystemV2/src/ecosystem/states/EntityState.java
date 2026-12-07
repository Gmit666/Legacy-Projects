package ecosystem.states;

import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.entities.LivingEntity;

import java.util.List;

/**
 * State Pattern.
 * Defines the common behavior contract for all living entity states.
 */
public interface EntityState {

    /**
     * Performs the behavior of the current state.
     *
     * @param entity living entity that performs the action
     * @param environment simulation environment
     * @return commands created by the state
     */
    List<SimulationCommand> doAction(LivingEntity entity, Environment environment);

    /**
     * Returns the state name.
     *
     * @return state name
     */
    String getName();

    /**
     * Checks whether entities in this state may reproduce.
     *
     * @return true if reproduction is allowed
     */
    boolean allowsReproduction();
}
