package ecosystem.decorators;

import ecosystem.commands.CommandActionProvider;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.LivingEntity;
import ecosystem.interfaces.Actable;

import java.util.ArrayList;
import java.util.List;

/**
 * Decorator Pattern.
 * Base decorator for temporary effects applied to living entities.
 */
public abstract class EntityDecorator extends LivingEntity implements CommandActionProvider {

    private static final int DEFAULT_DURATION = 10;

    private final LivingEntity decoratedEntity;
    private final Actable decoratedActable;
    private int remainingDuration;

    /**
     * Creates a decorator around a living entity.
     *
     * @param decoratedEntity entity that receives the temporary effect
     */
    public EntityDecorator(LivingEntity decoratedEntity) {
        super(decoratedEntity.getSymbol(), decoratedEntity.getMaxEnergy());
        this.decoratedEntity = decoratedEntity;
        this.decoratedActable = decoratedEntity;
        this.remainingDuration = DEFAULT_DURATION;
        setPosition(decoratedEntity.getPosition());
    }

    /**
     * Creates the commands of the decorated entity and appends the decorator effect command.
     *
     * @param environment simulation environment
     * @return commands to execute
     */
    @Override
    public List<SimulationCommand> createActionCommands(Environment environment) {
        List<SimulationCommand> commands = new ArrayList<>();

        commands.addAll(createDecoratedCommands(environment));
        commands.add(createEffectCommand());

        return commands;
    }

    /**
     * Executes the decorated entity directly when needed.
     *
     * @param environment simulation environment
     * @return true if the action succeeded
     */
    @Override
    public boolean act(Environment environment) {
        return decoratedActable.act(environment);
    }

    private List<SimulationCommand> createDecoratedCommands(Environment environment) {
        List<SimulationCommand> commands = new ArrayList<>();

        if (decoratedEntity instanceof CommandActionProvider provider) {
            commands.addAll(provider.createActionCommands(environment));
            return commands;
        }

        commands.add(new SimulationCommand() {
            @Override
            public boolean execute(Environment environment) {
                return decoratedActable.act(environment);
            }

            @Override
            public String getDescription() {
                return decoratedEntity.getClass().getSimpleName() + " acted";
            }
        });

        return commands;
    }

    protected SimulationCommand createEffectCommand() {
        return new SimulationCommand() {
            @Override
            public boolean execute(Environment environment) {
                applyEffect(environment);
                remainingDuration--;

                if (remainingDuration <= 0) {
                    environment.removeDecorator(EntityDecorator.this);
                }

                return true;
            }

            @Override
            public String getDescription() {
                return getDecoratorName()
                        + " effect applied to "
                        + decoratedEntity.getClass().getSimpleName();
            }
        };
    }

    /**
     * Applies the concrete decorator effect.
     *
     * @param environment simulation environment
     */
    protected abstract void applyEffect(Environment environment);

    /**
     * Returns the decorator effect name.
     *
     * @return decorator name
     */
    public abstract String getDecoratorName();

    /**
     * Returns the original decorated entity.
     *
     * @return decorated entity
     */
    public LivingEntity getDecoratedEntity() {
        return decoratedEntity;
    }

    /**
     * Checks whether this decorator wraps the given entity.
     *
     * @param entity entity to check
     * @return true if this decorator wraps the entity
     */
    public boolean wraps(AbstractEntity entity) {
        return decoratedEntity == entity;
    }

    /**
     * Returns the remaining effect duration.
     *
     * @return remaining action count
     */
    public int getRemainingDuration() {
        return remainingDuration;
    }

    /**
     * Returns whether the decorated entity is alive.
     *
     * @return true if alive
     */
    @Override
    public boolean getAlive() {
        return decoratedEntity.getAlive();
    }

    /**
     * Kills the decorated entity.
     */
    @Override
    public void kill() {
        decoratedEntity.kill();
    }

    /**
     * Returns the decorated entity position.
     *
     * @return current position
     */
    @Override
    public Position getPosition() {
        return decoratedEntity.getPosition();
    }

    /**
     * Updates the decorated entity position.
     *
     * @param position new position
     */
    @Override
    public void setPosition(Position position) {
        decoratedEntity.setPosition(position);
        super.setPosition(position);
    }

    /**
     * Returns the decorated entity symbol.
     *
     * @return entity symbol
     */
    @Override
    public char getSymbol() {
        return decoratedEntity.getSymbol();
    }

    /**
     * Returns the decorated entity current energy.
     *
     * @return current energy
     */
    @Override
    public int getEnergy() {
        return decoratedEntity.getEnergy();
    }

    /**
     * Returns the decorated entity maximum energy.
     *
     * @return maximum energy
     */
    @Override
    public int getMaxEnergy() {
        return decoratedEntity.getMaxEnergy();
    }

    /**
     * Updates the decorated entity energy.
     *
     * @param energy new energy value
     */
    @Override
    public void setEnergy(int energy) {
        decoratedEntity.setEnergy(energy);
    }

    /**
     * Adds energy to the decorated entity.
     *
     * @param amount energy amount
     */
    @Override
    public void gainEnergy(double amount) {
        decoratedEntity.gainEnergy(amount);
    }

    /**
     * Removes energy from the decorated entity.
     *
     * @param amount energy amount
     */
    @Override
    public void loseEnergy(int amount) {
        decoratedEntity.loseEnergy(amount);
    }

    /**
     * Returns the decorated entity energy percentage.
     *
     * @return energy percentage
     */
    @Override
    public double getEnergyPercentage() {
        return decoratedEntity.getEnergyPercentage();
    }

    /**
     * Returns a readable description of the decorated entity.
     *
     * @return entity description
     */
    @Override
    public String toString() {
        return decoratedEntity.toString()
                + " Effect: "
                + getDecoratorName()
                + " Duration: "
                + remainingDuration;
    }
}