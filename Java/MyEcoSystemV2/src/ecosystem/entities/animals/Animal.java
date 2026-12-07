package ecosystem.entities.animals;

import ecosystem.behaviors.FeedingBehavior;
import ecosystem.behaviors.MovementStrategy;
import ecosystem.commands.CommandActionProvider;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.LivingEntity;
import ecosystem.interfaces.Consumable;
import ecosystem.interfaces.Eater;
import ecosystem.interfaces.EdibleByCarnivore;
import ecosystem.interfaces.Moveable;
import ecosystem.interfaces.Sensory;
import ecosystem.states.EntityState;
import ecosystem.states.IdleState;

import java.util.List;

public abstract class Animal extends LivingEntity implements Moveable, Consumable, Eater, Sensory, EdibleByCarnivore, CommandActionProvider {

    private int visionRange;
    private MovementStrategy movementStrategy;
    private FeedingBehavior feedingBehavior;
    private EntityState currentState;

    public Animal(char symbol,
                  int maxEnergy,
                  MovementStrategy movementStrategy,
                  FeedingBehavior feedingBehavior) {
        super(symbol, maxEnergy);
        this.visionRange = 2;
        this.movementStrategy = movementStrategy;
        this.feedingBehavior = feedingBehavior;
        this.currentState = new IdleState();
    }

    @Override
    public boolean act(Environment environment) {
        List<SimulationCommand> commands = createActionCommands(environment);

        for (SimulationCommand command : commands) {
            command.execute(environment);
        }

        return getAlive();
    }

    @Override
    public List<SimulationCommand> createActionCommands(Environment environment) {
        increaseAge();
        return currentState.doAction(this, environment);
    }

    @Override
    public SimulationCommand createMovementCommand(Environment environment) {
        return movementStrategy.createMoveCommand(this, environment);
    }

    @Override
    public SimulationCommand createFeedingCommand(Environment environment) {
        return feedingBehavior.createEatCommand(this, environment);
    }

    @Override
    public boolean reachedSleepingArea(Environment environment) {
        return environment.isSleepingPosition(getPosition());
    }

    @Override
    public void setCurrentState(EntityState currentState) {
        this.currentState = currentState;
    }

    @Override
    public String getCurrentStateName() {
        return currentState.getName();
    }

    @Override
    public boolean canReproduceInCurrentState() {
        return currentState.allowsReproduction();
    }

    @Override
    public List<AbstractEntity> sense(Environment environment) {
        return environment.getNearbyEntities(this, visionRange);
    }

    @Override
    public int getNutritionValue() {
        return (int) (getEnergy() * 0.8);
    }

    @Override
    public void onConsume() {
        kill();
    }

    public int getVisionRange() {
        return visionRange;
    }

    public MovementStrategy getMovementStrategy() {
        return movementStrategy;
    }

    public FeedingBehavior getFeedingBehavior() {
        return feedingBehavior;
    }

    @Override
    public void setPosition(Position position) {
        super.setPosition(position);
    }

    @Override
    public Position getPosition() {
        return super.getPosition();
    }

    @Override
    public boolean Move(Environment environment) {
        SimulationCommand moveCommand = createMovementCommand(environment);

        if (moveCommand == null) {
            return false;
        }

        return moveCommand.execute(environment);
    }

    @Override
    public boolean eat(Consumable target) {
        if (target == null) {
            return false;
        }

        gainEnergy(target.getNutritionValue());
        target.onConsume();
        return true;
    }

    @Override
    public String toString() {
        return super.toString() + " State: " + getCurrentStateName();
    }
}