package ecosystem.concurrent;

import ecosystem.commands.CommandSubmitter;
import ecosystem.commands.EntityActCommand;
import ecosystem.core.Environment;
import ecosystem.core.SimulationEngine;
import ecosystem.entities.AbstractEntity;

import java.util.Random;

/**
 * Runs an active entity in its own repeated task loop.
 */
public class EntityTask implements Runnable {

    private final AbstractEntity entity;
    private final Environment environment;
    private final SimulationEngine engine;
    private final CommandSubmitter commandSubmitter;
    private final Random random;

    /**
     * Creates a new EntityTask instance.
     * @param entity value used by this operation
     * @param environment value used by this operation
     * @param engine value used by this operation
     * @param commandSubmitter value used by this operation
     */
    public EntityTask(AbstractEntity entity,
                      Environment environment,
                      SimulationEngine engine,
                      CommandSubmitter commandSubmitter) {
        this.entity = entity;
        this.environment = environment;
        this.engine = engine;
        this.commandSubmitter = commandSubmitter;
        this.random = new Random();
    }

    /**
     * Runs the task loop.
     */
    @Override
    public void run() {
        while (engine.isRunning() && entity.getAlive()) {
            try {
                engine.waitIfPaused();

                int delay = 500 + random.nextInt(1001);
                Thread.sleep(delay);

                if (!engine.isRunning()) {
                    break;
                }

                if (!entity.getAlive()) {
                    break;
                }

                if (!environment.containsEntity(entity)) {
                    break;
                }

                commandSubmitter.submitCommand(new EntityActCommand(entity));

                if (environment.getNearbyEntities(entity, 1).isEmpty()) {
                    environment.waitForWorldChange(300);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException e) {
                engine.log("Thread error for " + entity.getClass().getSimpleName() + ": " + e.getMessage());
                break;
            }
        }
    }
}
