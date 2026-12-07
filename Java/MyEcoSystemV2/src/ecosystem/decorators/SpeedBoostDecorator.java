package ecosystem.decorators;

import ecosystem.commands.CommandActionProvider;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.entities.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Decorator Pattern.
 * Applies a speed boost effect that causes a living entity to act twice during one action cycle.
 */
public class SpeedBoostDecorator extends EntityDecorator {

    /**
     * Creates a speed-boost decorator.
     *
     * @param decoratedEntity entity that receives speed boost
     */
    public SpeedBoostDecorator(LivingEntity decoratedEntity) {
        super(decoratedEntity);
    }

    /**
     * Creates two action groups for the decorated entity and then applies duration reduction.
     *
     * @param environment simulation environment
     * @return commands to execute
     */
    @Override
    public List<SimulationCommand> createActionCommands(Environment environment) {
        List<SimulationCommand> commands = new ArrayList<>();

        LivingEntity decoratedEntity = getDecoratedEntity();

        if (decoratedEntity instanceof CommandActionProvider provider) {
            commands.addAll(provider.createActionCommands(environment));
            commands.addAll(provider.createActionCommands(environment));
        } else {
            commands.add(new SimulationCommand() {
                @Override
                public boolean execute(Environment environment) {
                    return decoratedEntity.act(environment);
                }

                @Override
                public String getDescription() {
                    return decoratedEntity.getClass().getSimpleName() + " acted with speed boost";
                }
            });

            commands.add(new SimulationCommand() {
                @Override
                public boolean execute(Environment environment) {
                    return decoratedEntity.act(environment);
                }

                @Override
                public String getDescription() {
                    return decoratedEntity.getClass().getSimpleName() + " acted again with speed boost";
                }
            });
        }

        commands.add(createEffectCommand());

        return commands;
    }

    /**
     * Logs the speed boost effect after the actions.
     *
     * @param environment simulation environment
     */
    @Override
    protected void applyEffect(Environment environment) {
        environment.logEvent(getDecoratedEntity().getClass().getSimpleName()
                + " acted faster because of speed boost");
    }

    /**
     * Returns the effect name.
     *
     * @return effect name
     */
    @Override
    public String getDecoratorName() {
        return "SpeedBoost";
    }
}