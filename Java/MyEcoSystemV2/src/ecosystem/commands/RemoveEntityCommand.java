package ecosystem.commands;

import ecosystem.core.Environment;
import ecosystem.entities.AbstractEntity;

/**
 * Removes an entity from the environment.
 */
public class RemoveEntityCommand implements SimulationCommand {

    private final AbstractEntity entity;

    /**
     * Creates a new RemoveEntityCommand instance.
     * @param entity value used by this operation
     */
    public RemoveEntityCommand(AbstractEntity entity) {
        this.entity = entity;
    }

    /**
     * Executes this command on the given environment.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean execute(Environment environment) {
        return environment.removeEntity(entity);
    }

    /**
     * Returns a short description of this command.
     * @return result of the operation
     */
    @Override
    public String getDescription() {
        if (entity == null) {
            return "Invalid remove entity command";
        }

        return "Remove " + entity.getClass().getSimpleName();
    }
}
