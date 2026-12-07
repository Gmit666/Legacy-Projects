package ecosystem.commands;

import ecosystem.core.Environment;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.animals.Animal;

/**
 * Consumes a target entity and gives nutrition to the eater.
 */
public class ConsumeCommand implements SimulationCommand {

    private final Animal eater;
    private final AbstractEntity target;

    /**
     * Creates a new ConsumeCommand instance.
     * @param eater value used by this operation
     * @param target value used by this operation
     */
    public ConsumeCommand(Animal eater, AbstractEntity target) {
        this.eater = eater;
        this.target = target;
    }

    /**
     * Executes this command on the given environment.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean execute(Environment environment) {
        return environment.consumeEntity(eater, target);
    }

    /**
     * Returns a short description of this command.
     * @return result of the operation
     */
    @Override
    public String getDescription() {
        if (eater == null || target == null) {
            return "Invalid consume";
        }

        return eater.getClass().getSimpleName()
                + " consumed "
                + target.getClass().getSimpleName()
                + " at "
                + target.getPosition();
    }
}
