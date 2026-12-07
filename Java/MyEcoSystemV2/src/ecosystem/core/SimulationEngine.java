package ecosystem.core;

import ecosystem.commands.CommandSubmitter;
import ecosystem.commands.EntityActCommand;
import ecosystem.commands.RemoveDeadEntitiesCommand;
import ecosystem.commands.SimulationCommand;
import ecosystem.concurrent.EntityTask;
import ecosystem.controller.SimulationController;
import ecosystem.entities.AbstractEntity;
import ecosystem.gui.MainFrame;
import ecosystem.interfaces.Actable;

import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Controls the multithreaded simulation, command queue, ticks, logging, and lifecycle state.
 */
public class SimulationEngine implements CommandSubmitter {

    private final Environment environment;
    private final Set<AbstractEntity> threadedEntities;
    private final BlockingQueue<SimulationCommand> commandQueue;
    private final SimulationLogger logger;

    private ExecutorService entityExecutor;
    private Thread commandWorker;

    private volatile boolean running;
    private volatile boolean paused;

    private int tickCounter;

    /**
     * Creates a new SimulationEngine instance.
     * @param environment value used by this operation
     */
    public SimulationEngine(Environment environment) {
        this.environment = environment;
        this.threadedEntities = ConcurrentHashMap.newKeySet();
        this.commandQueue = new LinkedBlockingQueue<>();
        this.logger = new SimulationLogger();
        this.tickCounter = 0;
        this.running = false;
        this.paused = false;
        this.environment.setEventLogger(this::log);
    }

    /**
     * Starts or resumes the simulation.
     */
    public synchronized void startSimulation() {
        if (running) {
            resumeSimulation();
            return;
        }

        running = true;
        paused = false;

        entityExecutor = Executors.newCachedThreadPool();
        startCommandWorker();
        startThreadsForNewEntities();

        log("Simulation started");
        environment.notifyObservers();
    }

    private synchronized void startCommandWorker() {
        if (commandWorker != null && commandWorker.isAlive()) {
            return;
        }

        commandWorker = new Thread(this::processCommands, "Simulation-Command-Worker");
        commandWorker.start();
    }

    private void processCommands() {
        while (running || !commandQueue.isEmpty()) {
            try {
                waitIfPaused();

                SimulationCommand command = commandQueue.take();
                boolean executed = environment.executeCommand(command);

                if (executed) {
                    incrementTick();
                }

                environment.executeCommand(new RemoveDeadEntitiesCommand());
                startThreadsForNewEntities();
                environment.notifyObservers();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                if (!running) {
                    break;
                }
            } catch (RuntimeException e) {
                log("Command worker error: " + e.getMessage());
            }
        }
    }

    /**
     * Submits a command for queued execution.
     * @param command value used by this operation
     */
    @Override
    public void submitCommand(SimulationCommand command) {
        if (command == null) {
            return;
        }

        if (!running) {
            return;
        }

        commandQueue.offer(command);
    }

    /**
     * Pauses the running simulation.
     */
    public synchronized void pauseSimulation() {
        if (!running) {
            return;
        }

        paused = true;
        log("Simulation paused");
    }

    /**
     * Resumes the paused simulation.
     */
    public synchronized void resumeSimulation() {
        if (!running) {
            return;
        }

        paused = false;
        notifyAll();
        log("Simulation resumed");
    }

    /**
     * Stops the simulation and shuts down worker threads.
     */
    public synchronized void shutdownSimulation() {
        running = false;
        paused = false;
        notifyAll();

        if (entityExecutor != null) {
            entityExecutor.shutdownNow();
            entityExecutor = null;
        }

        if (commandWorker != null) {
            commandWorker.interrupt();
            commandWorker = null;
        }

        commandQueue.clear();
        threadedEntities.clear();

        log("Simulation stopped");
        environment.notifyObservers();
    }

    /**
     * Starts task threads for entities without an active task.
     */
    public synchronized void startThreadsForNewEntities() {
        if (!running || entityExecutor == null) {
            return;
        }

        for (AbstractEntity entity : environment.getEntities()) {
            startEntityThread(entity);
        }
    }

    /**
     * Starts a task thread for one entity.
     * @param entity value used by this operation
     */
    public synchronized void startEntityThread(AbstractEntity entity) {
        if (!running || entityExecutor == null || entity == null || !entity.getAlive()) {
            return;
        }

        if (!(entity instanceof Actable)) {
            return;
        }

        if (threadedEntities.contains(entity)) {
            return;
        }

        threadedEntities.add(entity);
        entityExecutor.execute(new EntityTask(entity, environment, this, this));
    }

    /**
     * Blocks the caller while the simulation is paused.
     */
    public void waitIfPaused() throws InterruptedException {
        synchronized (this) {
            while (running && paused) {
                wait();
            }
        }
    }

    /**
     * Performs a single manual simulation tick.
     */
    public void tick() {
        if (running) {
            return;
        }

        List<AbstractEntity> copy = environment.getEntities();

        for (AbstractEntity entity : copy) {
            if (entity instanceof Actable && entity.getAlive()) {
                boolean executed = environment.executeCommand(new EntityActCommand(entity));

                if (executed) {
                    incrementTick();
                }
            }
        }

        environment.executeCommand(new RemoveDeadEntitiesCommand());
        environment.notifyObservers();
    }

    private synchronized void incrementTick() {
        tickCounter++;
    }

    /**
     * Executes the resetTicks operation.
     */
    public synchronized void resetTicks() {
        tickCounter = 0;
        environment.notifyObservers();
    }

    /**
     * Returns the number of executed ticks.
     * @return result of the operation
     */
    public synchronized int getTickCounter() {
        return tickCounter;
    }

    /**
     * Returns the simulation environment.
     * @return result of the operation
     */
    public Environment getEnvironment() {
        return environment;
    }

    /**
     * Returns the simulation logger.
     * @return result of the operation
     */
    public SimulationLogger getLogger() {
        return logger;
    }

    /**
     * Returns whether the simulation is running.
     * @return result of the operation
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Returns whether the simulation is paused.
     * @return result of the operation
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * Writes a simulation log message.
     * @param message value used by this operation
     */
    public void log(String message) {
        logger.log(message);
    }

    /**
     * Starts the application.
     * @param args value used by this operation
     */
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            Environment environment = new Environment(10, 10);

            SimulationEngine engine = new SimulationEngine(environment);
            SimulationController controller = new SimulationController(environment, engine);
            controller.addInitialEntities();

            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}
