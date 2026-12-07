package ecosystem.commands;

import ecosystem.core.Environment;
import ecosystem.entities.AbstractEntity;
import ecosystem.interfaces.Actable;

import java.util.ArrayList;
import java.util.List;

/**
 * Executes one action cycle for an entity.
 */
public class EntityActCommand implements SimulationCommand {

    private final AbstractEntity entity;
    private final List<String> executedDescriptions;

    /**
     * Creates a new EntityActCommand instance.
     * @param entity value used by this operation
     */
    public EntityActCommand(AbstractEntity entity) {
        this.entity = entity;
        this.executedDescriptions = new ArrayList<>();
    }

    /**
     * Executes this command on the given environment.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean execute(Environment environment) {
        executedDescriptions.clear();

        if (entity == null || !entity.getAlive()) {
            return false;
        }

        if (entity instanceof CommandActionProvider provider) {
            List<SimulationCommand> commands = provider.createActionCommands(environment);
            boolean executedAny = false;

            for (SimulationCommand command : commands) {
                if (command != null) {
                    boolean executed = command.execute(environment);

                    if (executed) {
                        executedAny = true;
                        executedDescriptions.add(command.getDescription());
                    }
                }
            }

            return executedAny;
        }

        if (entity instanceof Actable actable) {
            boolean executed = actable.act(environment);

            if (executed) {
                executedDescriptions.add(entity.getClass().getSimpleName() + " acted");
            }

            return executed;
        }

        return false;
    }

    /**
     * Returns a short description of this command.
     * @return result of the operation
     */
    @Override
    public String getDescription() {
        if (executedDescriptions.isEmpty()) {
            if (entity == null) {
                return "Invalid entity action";
            }

            return entity.getClass().getSimpleName() + " had no available action";
        }

        return String.join(" | ", executedDescriptions);
    }
}
