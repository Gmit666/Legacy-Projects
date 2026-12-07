package ecosystem.entities.animals;

import ecosystem.behaviors.HerbivoreBehaviour;
import ecosystem.behaviors.RandomMovement;
import ecosystem.commands.ReproduceCommand;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.interfaces.EdibleByCarnivore;
import ecosystem.interfaces.Reproducible;

import java.util.List;
import java.util.Random;

/**
 * Represents a herbivore animal that can reproduce.
 */
public class Rabbit extends Animal implements Reproducible, EdibleByCarnivore {

    private Random random;

    /**
     * Creates a rabbit with random movement and herbivore feeding behavior.
     */
    public Rabbit() {
        super('R', 50, new RandomMovement(), new HerbivoreBehaviour());
        this.random = new Random();
    }

    /**
     * Creates the rabbit action commands, including reproduction when allowed.
     *
     * @param environment simulation environment
     * @return action commands
     */
    @Override
    public List<SimulationCommand> createActionCommands(Environment environment) {
        List<SimulationCommand> commands = super.createActionCommands(environment);

        if (!canReproduceInCurrentState()) {
            return commands;
        }

        SimulationCommand reproduceCommand = createReproduceCommand(environment);

        if (reproduceCommand != null) {
            commands.add(reproduceCommand);
        }

        return commands;
    }

    private SimulationCommand createReproduceCommand(Environment environment) {
        if (environment == null || !getAlive() || getEnergy() <= 30) {
            return null;
        }

        int chance = random.nextInt(100);

        if (chance >= 30) {
            return null;
        }

        Position position = findFreeReproductionPosition(environment);

        if (position == null) {
            return null;
        }

        Rabbit babyRabbit = new Rabbit();
        babyRabbit.setPosition(position);

        return new ReproduceCommand(this, babyRabbit);
    }

    private Position findFreeReproductionPosition(Environment environment) {
        Position parentPosition = getPosition();

        Position[] possiblePositions = {
                parentPosition.move(-1, 0),
                parentPosition.move(1, 0),
                parentPosition.move(0, -1),
                parentPosition.move(0, 1)
        };

        for (Position position : possiblePositions) {
            if (environment.isPositionFree(position)) {
                return position;
            }
        }

        return null;
    }

    /**
     * Attempts to reproduce immediately.
     *
     * @param environment simulation environment
     * @return true if reproduction succeeded
     */
    @Override
    public boolean reproduce(Environment environment) {
        if (!canReproduceInCurrentState()) {
            return false;
        }

        SimulationCommand command = createReproduceCommand(environment);

        if (command == null) {
            return false;
        }

        return command.execute(environment);
    }
}