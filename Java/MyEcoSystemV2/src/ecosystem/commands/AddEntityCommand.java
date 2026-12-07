package ecosystem.commands;

import ecosystem.core.Environment;
import ecosystem.entities.AbstractEntity;

/**
 * Adds an entity to the environment.
 */
public class AddEntityCommand implements SimulationCommand {

    private final AbstractEntity entity;

    /**
     * Creates a new AddEntityCommand instance.
     * @param entity value used by this operation
     */
    public AddEntityCommand(AbstractEntity entity) {
        this.entity = entity;
    }

    /**
     * Executes this command on the given environment.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean execute(Environment environment) {
        return environment.addEntity(entity);
    }

    /**
     * Returns a short description of this command.
     * @return result of the operation
     */
    @Override
    public String getDescription() {
        if (entity == null) {
            return "Invalid add entity command";
        }

        return "Add " + entity.getClass().getSimpleName();
    }
}
