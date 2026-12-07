package ecosystem.entities.plants;

import ecosystem.commands.CommandActionProvider;
import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.entities.LivingEntity;
import ecosystem.interfaces.Consumable;
import ecosystem.interfaces.EdibleByHerbivore;
import ecosystem.interfaces.Reproducible;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Base class for plants that can grow, be consumed, and reproduce.
 */
public abstract class Plant extends LivingEntity implements Consumable, Reproducible, EdibleByHerbivore, CommandActionProvider {

    private int maxEnergy;
    private int growthRate;
    private double reproductionChance;
    private Random random;

    /**
     * Creates a new Plant instance.
     * @param symbol value used by this operation
     * @param maxEnergy value used by this operation
     * @param growthRate value used by this operation
     * @param reproductionChance value used by this operation
     */
    public Plant(char symbol,
                 int maxEnergy,
                 int growthRate,
                 double reproductionChance) {

        super(symbol, maxEnergy);

        this.maxEnergy = maxEnergy;
        this.growthRate = growthRate;
        this.reproductionChance = reproductionChance;
        this.random = new Random();
    }

    /**
     * Performs one action cycle.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean act(Environment environment) {
        boolean performedAction = false;
        List<SimulationCommand> commands = createActionCommands(environment);

        for (SimulationCommand command : commands) {
            if (command != null) {
                performedAction = command.execute(environment) || performedAction;
            }
        }

        return performedAction || getAlive();
    }

    /**
     * Creates the commands needed for one action cycle.
     * @param environment value used by this operation
     * @return result of the operation
     */
    @Override
    public List<SimulationCommand> createActionCommands(Environment environment) {
        List<SimulationCommand> commands = new ArrayList<>();

        if (!getAlive()) {
            return commands;
        }

        grow(environment);

        if (random.nextDouble() < reproductionChance) {
            SimulationCommand reproduceCommand = createReproduceCommand(environment);

            if (reproduceCommand != null) {
                commands.add(reproduceCommand);
            }
        }

        return commands;
    }

    private void grow(Environment environment) {
        int missingEnergy = maxEnergy - getEnergy();

        if (missingEnergy <= 0) {
            return;
        }

        int energyToAdd = Math.min(growthRate, missingEnergy);
        gainEnergy(energyToAdd);

        environment.logEvent(getClass().getSimpleName()
                + " grew by "
                + energyToAdd
                + " energy");
    }

    protected abstract SimulationCommand createReproduceCommand(Environment environment);

    /**
     * Returns the nutrition value of this object.
     * @return result of the operation
     */
    @Override
    public int getNutritionValue() {
        return getEnergy();
    }

    /**
     * Handles what happens when this object is consumed.
     */
    @Override
    public void onConsume() {
        kill();
    }

    protected Position getNearbyPosition(Environment environment, int minDistance, int maxDistance) {
        Position current = getPosition();

        for (int i = 0; i < 20; i++) {
            int dx = random.nextInt(maxDistance * 2 + 1) - maxDistance;
            int dy = random.nextInt(maxDistance * 2 + 1) - maxDistance;

            int distance = Math.abs(dx) + Math.abs(dy);

            if (distance >= minDistance && distance <= maxDistance) {
                Position newPosition = current.move(dx, dy);

                if (environment.isPositionFree(newPosition)) {
                    return newPosition;
                }
            }
        }

        return null;
    }
}
