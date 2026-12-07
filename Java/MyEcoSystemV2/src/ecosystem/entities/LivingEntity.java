package ecosystem.entities;

import ecosystem.commands.SimulationCommand;
import ecosystem.core.Environment;
import ecosystem.interfaces.Actable;
import ecosystem.states.EntityState;

import java.util.ArrayList;
import java.util.List;

public abstract class LivingEntity extends AbstractEntity implements Actable {

    private int maxEnergy;
    private int energy;
    private int age;

    public LivingEntity(char symbol, int maxEnergy) {
        super(symbol);
        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy;
        this.age = 0;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public void setEnergy(int energy) {
        this.energy = Math.max(0, Math.min(energy, maxEnergy));

        if (this.energy <= 0) {
            kill();
        }
    }

    public double getEnergyPercentage() {
        if (maxEnergy == 0) {
            return 0;
        }

        return (double) energy / maxEnergy;
    }

    public void gainEnergy(double amount) {
        setEnergy(this.energy + (int) amount);
    }

    public void loseEnergy(int amount) {
        setEnergy(this.energy - amount);
    }

    public int getAge() {
        return age;
    }

    public void increaseAge() {
        this.age++;
    }

    @Override
    public boolean act(Environment env) {
        increaseAge();
        loseEnergy(2);
        return getAlive();
    }

    public List<SimulationCommand> createStateCommands(Environment environment) {
        return new ArrayList<>();
    }

    public SimulationCommand createMovementCommand(Environment environment) {
        return null;
    }

    public SimulationCommand createFeedingCommand(Environment environment) {
        return null;
    }

    public boolean reachedSleepingArea(Environment environment) {
        return false;
    }

    public void setCurrentState(EntityState state) {
    }

    public String getCurrentStateName() {
        return "";
    }

    public boolean canReproduceInCurrentState() {
        return true;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " " +
                getPosition() + " " +
                "Energy: " + energy + " " +
                "Alive: " + getAlive();
    }
}