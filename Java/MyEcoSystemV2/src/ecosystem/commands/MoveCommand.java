package ecosystem.commands;

import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.entities.AbstractEntity;

/**
 * Moves an entity to a destination position.
 */
public class MoveCommand implements SimulationCommand {

    private final AbstractEntity entity;
    private final Position destination;
    private Position source;

    /**
     * Creates a new MoveCommand instance.
     * @param entity value used by this operation
     * @param destination value used by this operation
     */
    public MoveCommand(AbstractEntity entity, Position destination) {
        this.entity = entity;
        this.destination = destination;
    }

    /**
     * Executes this command on the given environment.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean execute(Environment environment) {
        if (entity != null) {
            source = entity.getPosition();
        }

        return environment.moveEntity(entity, destination);
    }

    /**
     * Returns a short description of this command.
     * @return result of the operation
     */
    @Override
    public String getDescription() {
        if (entity == null) {
            return "Invalid move";
        }

        return entity.getClass().getSimpleName()
                + " moved from "
                + source
                + " to "
                + destination;
    }
}
