package ecosystem.commands;

import ecosystem.core.Environment;
import ecosystem.entities.AbstractEntity;

/**
 * Adds an offspring entity created by reproduction.
 */
public class ReproduceCommand implements SimulationCommand {

    private final AbstractEntity parent;
    private final AbstractEntity offspring;

    /**
     * Creates a new ReproduceCommand instance.
     * @param parent value used by this operation
     * @param offspring value used by this operation
     */
    public ReproduceCommand(AbstractEntity parent, AbstractEntity offspring) {
        this.parent = parent;
        this.offspring = offspring;
    }

    /**
     * Executes this command on the given environment.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean execute(Environment environment) {
        boolean added = environment.addEntity(offspring);

        if (added) {
            environment.logEvent(parent.getClass().getSimpleName()
                    + " reproduced and created "
                    + offspring.getClass().getSimpleName()
                    + " at "
                    + offspring.getPosition());
        }

        return added;
    }

    /**
     * Returns a short description of this command.
     * @return result of the operation
     */
    @Override
    public String getDescription() {
        if (parent == null || offspring == null) {
            return "Invalid reproduction";
        }

        return parent.getClass().getSimpleName()
                + " reproduced and created "
                + offspring.getClass().getSimpleName();
    }
}
