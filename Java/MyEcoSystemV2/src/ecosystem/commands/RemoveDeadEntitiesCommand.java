package ecosystem.commands;

import ecosystem.core.Environment;

/**
 * Removes all dead entities from the environment.
 */
public class RemoveDeadEntitiesCommand implements SimulationCommand {

    /**
     * Executes this command on the given environment.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean execute(Environment environment) {
        environment.removeDeadEntities();
        return true;
    }

    /**
     * Returns a short description of this command.
     * @return result of the operation
     */
    @Override
    public String getDescription() {
        return "Remove dead entities";
    }
}
