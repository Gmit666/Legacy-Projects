package ecosystem.controller;

import ecosystem.commands.AddEntityCommand;
import ecosystem.core.Environment;
import ecosystem.core.Position;
import ecosystem.core.SimulationEngine;
import ecosystem.core.SimulationLogger;
import ecosystem.decorators.PoisonedDecorator;
import ecosystem.decorators.SpeedBoostDecorator;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.LivingEntity;
import ecosystem.factory.EntityFactory;

/**
 * Connects the GUI actions to the simulation model.
 */
public class SimulationController {

    private final Environment environment;
    private final SimulationEngine engine;

    /**
     * Creates a simulation controller.
     *
     * @param environment simulation environment
     * @param engine simulation engine
     */
    public SimulationController(Environment environment, SimulationEngine engine) {
        this.environment = environment;
        this.engine = engine;
    }

    /**
     * Starts the simulation.
     */
    public void startSimulation() {
        engine.startSimulation();
    }

    /**
     * Pauses the simulation.
     */
    public void pauseSimulation() {
        engine.pauseSimulation();
    }

    /**
     * Resumes the simulation.
     */
    public void resumeSimulation() {
        engine.resumeSimulation();
    }

    /**
     * Stops the simulation.
     */
    public void stopSimulation() {
        engine.shutdownSimulation();
    }

    /**
     * Executes one manual tick when the simulation is not running.
     */
    public void tick() {
        if (!engine.isRunning()) {
            engine.tick();
        }
    }

    /**
     * Resets the simulation to its initial state.
     */
    public void resetToInitialState() {
        boolean wasRunning = engine.isRunning();

        engine.shutdownSimulation();
        environment.clear();
        engine.resetTicks();
        addInitialEntities();

        if (wasRunning) {
            engine.startSimulation();
        }

        environment.notifyObservers();
    }

    /**
     * Adds the initial entities to the environment.
     */
    public void addInitialEntities() {
        addInitialEntity("Lion", 1, 1, 100);
        addInitialEntity("Deer", 3, 3, 80);
        addInitialEntity("Rabbit", 5, 5, 50);
        addInitialEntity("OakTree", 2, 2, 120);
        addInitialEntity("Flower", 7, 7, 70);
        addInitialEntity("Rock", 4, 4, 0);
        addInitialEntity("Water", 6, 6, 0);
    }

    private void addInitialEntity(String type, int row, int col, int initialEnergy) {
        Position position = new Position(row, col);
        AbstractEntity entity = EntityFactory.createEntity(type, position, initialEnergy);

        if (entity != null) {
            environment.addEntity(entity);
        }
    }

    /**
     * Adds an entity to the simulation.
     *
     * @param type entity type
     * @param row row position
     * @param col column position
     * @param initialEnergy initial energy
     * @return true if the entity was added
     */
    public boolean addEntity(String type, int row, int col, int initialEnergy) {
        Position position = new Position(row, col);

        if (!environment.isPositionInside(position)) {
            return false;
        }

        if (!environment.isPositionFree(position)) {
            return false;
        }

        AbstractEntity entity = EntityFactory.createEntity(type, position, initialEnergy);

        if (entity == null) {
            return false;
        }

        if (engine.isRunning()) {
            engine.submitCommand(new AddEntityCommand(entity));
            return true;
        }

        return environment.addEntity(entity);
    }

    /**
     * Applies poison effect to a selected entity.
     *
     * @param entity selected entity
     * @return true if poison was applied
     */
    public boolean applyPoison(AbstractEntity entity) {
        if (!(entity instanceof LivingEntity livingEntity)) {
            return false;
        }

        if (entity instanceof ecosystem.decorators.EntityDecorator) {
            return false;
        }

        PoisonedDecorator decorator = new PoisonedDecorator(livingEntity);
        boolean replaced = environment.replaceEntity(entity, decorator);

        if (replaced) {
            engine.startThreadsForNewEntities();
        }

        return replaced;
    }

    /**
     * Applies speed boost effect to a selected entity.
     *
     * @param entity selected entity
     * @return true if speed boost was applied
     */
    public boolean applySpeedBoost(AbstractEntity entity) {
        if (!(entity instanceof LivingEntity livingEntity)) {
            return false;
        }

        if (entity instanceof ecosystem.decorators.EntityDecorator) {
            return false;
        }

        SpeedBoostDecorator decorator = new SpeedBoostDecorator(livingEntity);
        boolean replaced = environment.replaceEntity(entity, decorator);

        if (replaced) {
            engine.startThreadsForNewEntities();
        }

        return replaced;
    }

    /**
     * Returns the environment.
     *
     * @return simulation environment
     */
    public Environment getEnvironment() {
        return environment;
    }

    /**
     * Returns the simulation logger.
     *
     * @return simulation logger
     */
    public SimulationLogger getLogger() {
        return engine.getLogger();
    }

    /**
     * Returns the tick counter.
     *
     * @return number of executed ticks
     */
    public int getTickCounter() {
        return engine.getTickCounter();
    }

    /**
     * Checks whether the simulation is running.
     *
     * @return true if running
     */
    public boolean isRunning() {
        return engine.isRunning();
    }

    /**
     * Checks whether the simulation is paused.
     *
     * @return true if paused
     */
    public boolean isPaused() {
        return engine.isPaused();
    }
}