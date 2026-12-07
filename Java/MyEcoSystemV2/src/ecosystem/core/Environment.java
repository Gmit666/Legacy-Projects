package ecosystem.core;

import ecosystem.commands.SimulationCommand;
import ecosystem.decorators.EntityDecorator;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.LivingEntity;
import ecosystem.entities.animals.Animal;
import ecosystem.interfaces.Consumable;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Represents the shared simulation world.
 * The environment stores all entities, protects shared access with a lock,
 * manages entity movement, consumption, replacement, and observer updates.
 */
public class Environment {

    private final int rows;
    private final int cols;
    private final List<EnvironmentObserver> observers;
    private final List<AbstractEntity> entities;
    private final ReentrantLock lock;
    private final Condition worldChanged;
    private SimulationEventLogger eventLogger;

    /**
     * Creates an environment with a fixed grid size.
     *
     * @param rows number of rows
     * @param cols number of columns
     */
    public Environment(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Environment size must be positive.");
        }

        this.rows = rows;
        this.cols = cols;
        this.observers = new ArrayList<>();
        this.entities = new ArrayList<>();
        this.lock = new ReentrantLock(true);
        this.worldChanged = lock.newCondition();
    }

    /**
     * Sets the logger used for simulation events.
     *
     * @param eventLogger logger used by the environment
     */
    public void setEventLogger(SimulationEventLogger eventLogger) {
        this.eventLogger = eventLogger;
    }

    /**
     * Writes an event message to the simulation logger.
     *
     * @param message event message
     */
    public void logEvent(String message) {
        if (eventLogger != null && message != null && !message.isBlank()) {
            eventLogger.logEvent(message);
        }
    }

    /**
     * Executes a simulation command while holding the environment lock.
     *
     * @param command command to execute
     * @return true if the command was executed successfully
     */
    public boolean executeCommand(SimulationCommand command) {
        if (command == null) {
            return false;
        }

        lock.lock();

        try {
            boolean result = command.execute(this);
            worldChanged.signalAll();
            notifyObservers();
            return result;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Waits for a change in the environment.
     *
     * @param milliseconds maximum wait time in milliseconds
     * @throws InterruptedException if the waiting thread is interrupted
     */
    public void waitForWorldChange(long milliseconds) throws InterruptedException {
        lock.lock();

        try {
            worldChanged.awaitNanos(milliseconds * 1_000_000);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Checks whether the environment currently contains the given entity.
     *
     * @param entity entity to check
     * @return true if the entity exists in the environment
     */
    public boolean containsEntity(AbstractEntity entity) {
        lock.lock();

        try {
            return findActiveEntity(entity) != null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Finds the actual entity stored in the environment.
     * If the given entity is wrapped by a decorator, the decorator is returned.
     *
     * @param entity entity to search for
     * @return active entity stored in the environment
     */
    private AbstractEntity findActiveEntity(AbstractEntity entity) {
        if (entity == null) {
            return null;
        }

        if (entities.contains(entity)) {
            return entity;
        }

        for (AbstractEntity current : entities) {
            if (current instanceof EntityDecorator decorator && decorator.wraps(entity)) {
                return decorator;
            }
        }

        return null;
    }

    /**
     * Returns the original entity used for interaction and logging.
     * If the given entity is a decorator, the wrapped entity is returned.
     *
     * @param entity entity or decorator
     * @return original interaction entity
     */
    private AbstractEntity getInteractionEntity(AbstractEntity entity) {
        if (entity instanceof EntityDecorator decorator) {
            return decorator.getDecoratedEntity();
        }

        return entity;
    }

    /**
     * Checks whether a position is inside the map boundaries.
     *
     * @param position position to check
     * @return true if the position is inside the map
     */
    public boolean isPositionInside(Position position) {
        if (position == null) {
            return false;
        }

        return position.getRow() >= 0 &&
                position.getRow() < rows &&
                position.getCol() >= 0 &&
                position.getCol() < cols;
    }

    /**
     * Checks whether a position is inside the map and not occupied.
     *
     * @param position position to check
     * @return true if the position is free
     */
    public boolean isPositionFree(Position position) {
        lock.lock();

        try {
            if (!isPositionInside(position)) {
                return false;
            }

            for (AbstractEntity entity : entities) {
                if (entity.getAlive() && entity.getPosition().equals(position)) {
                    return false;
                }
            }

            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Moves an entity to a destination position.
     * If the entity is wrapped by a decorator, the decorator is moved.
     *
     * @param entity entity to move
     * @param destination target position
     * @return true if movement succeeded
     */
    public boolean moveEntity(AbstractEntity entity, Position destination) {
        lock.lock();

        try {
            if (entity == null || destination == null) {
                return false;
            }

            AbstractEntity activeEntity = findActiveEntity(entity);

            if (activeEntity == null || !activeEntity.getAlive()) {
                return false;
            }

            if (!isPositionFree(destination)) {
                return false;
            }

            Position source = activeEntity.getPosition();
            activeEntity.setPosition(destination);

            logEvent(getInteractionEntity(activeEntity).getClass().getSimpleName()
                    + " moved from "
                    + source
                    + " to "
                    + destination);

            worldChanged.signalAll();
            notifyObservers();
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Allows an animal to consume another entity.
     * Decorated entities are resolved to their active or wrapped form as needed.
     *
     * @param eater animal that consumes
     * @param target entity being consumed
     * @return true if consumption succeeded
     */
    public boolean consumeEntity(Animal eater, AbstractEntity target) {
        lock.lock();

        try {
            if (eater == null || target == null) {
                return false;
            }

            AbstractEntity activeEater = findActiveEntity(eater);
            AbstractEntity activeTarget = findActiveEntity(target);

            if (activeEater == null || activeTarget == null) {
                return false;
            }

            if (!activeEater.getAlive() || !activeTarget.getAlive()) {
                return false;
            }

            AbstractEntity interactionTarget = getInteractionEntity(activeTarget);

            if (!(interactionTarget instanceof Consumable consumable)) {
                return false;
            }

            eater.gainEnergy(consumable.getNutritionValue());
            consumable.onConsume();

            logEvent(eater.getClass().getSimpleName()
                    + " consumed "
                    + interactionTarget.getClass().getSimpleName()
                    + " at "
                    + activeTarget.getPosition());

            if (!interactionTarget.getAlive()) {
                logEvent(interactionTarget.getClass().getSimpleName() + " died");
            }

            removeDeadEntities();

            worldChanged.signalAll();
            notifyObservers();
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns all nearby entities within a given range.
     *
     * @param entity center entity
     * @param range search range
     * @return list of nearby entities
     */
    public List<AbstractEntity> getNearbyEntities(AbstractEntity entity, int range) {
        lock.lock();

        try {
            List<AbstractEntity> nearby = new ArrayList<>();

            if (entity == null || entity.getPosition() == null) {
                return nearby;
            }

            Position current = entity.getPosition();

            for (AbstractEntity other : entities) {
                AbstractEntity interactionEntity = getInteractionEntity(other);

                if (interactionEntity != entity &&
                        other != entity &&
                        other.getAlive() &&
                        other.getPosition() != null) {

                    int distance = current.distanceTo(other.getPosition());

                    if (distance <= range) {
                        nearby.add(interactionEntity);
                    }
                }
            }

            return nearby;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Adds an entity to the environment.
     *
     * @param entity entity to add
     * @return true if the entity was added successfully
     */
    public boolean addEntity(AbstractEntity entity) {
        lock.lock();

        try {
            if (entity == null) {
                return false;
            }

            if (!isPositionFree(entity.getPosition())) {
                return false;
            }

            entities.add(entity);

            logEvent(getInteractionEntity(entity).getClass().getSimpleName()
                    + " added at "
                    + entity.getPosition());

            worldChanged.signalAll();
            notifyObservers();
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Removes an entity from the environment.
     * If the entity is wrapped by a decorator, the active decorator is removed.
     *
     * @param entity entity to remove
     * @return true if the entity was removed
     */
    public boolean removeEntity(AbstractEntity entity) {
        lock.lock();

        try {
            AbstractEntity activeEntity = findActiveEntity(entity);
            boolean removed = activeEntity != null && entities.remove(activeEntity);

            if (removed) {
                logEvent(getInteractionEntity(activeEntity).getClass().getSimpleName() + " removed");
                worldChanged.signalAll();
                notifyObservers();
            }

            return removed;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Replaces an entity with another entity while preserving its position.
     * This is used when applying decorators.
     *
     * @param oldEntity entity being replaced
     * @param newEntity replacement entity
     * @return true if replacement succeeded
     */
    public boolean replaceEntity(AbstractEntity oldEntity, AbstractEntity newEntity) {
        lock.lock();

        try {
            if (oldEntity == null || newEntity == null) {
                return false;
            }

            int index = entities.indexOf(oldEntity);

            if (index == -1) {
                return false;
            }

            newEntity.setPosition(oldEntity.getPosition());
            entities.set(index, newEntity);

            logEvent(getInteractionEntity(oldEntity).getClass().getSimpleName()
                    + " was decorated with "
                    + newEntity.getClass().getSimpleName());

            worldChanged.signalAll();
            notifyObservers();
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Removes a decorator and restores the original decorated entity.
     *
     * @param decorator decorator to remove
     * @return true if the decorator was removed and the original entity was restored
     */
    public boolean removeDecorator(EntityDecorator decorator) {
        lock.lock();

        try {
            if (decorator == null) {
                return false;
            }

            LivingEntity originalEntity = decorator.getDecoratedEntity();
            originalEntity.setPosition(decorator.getPosition());

            int index = entities.indexOf(decorator);

            if (index == -1) {
                return false;
            }

            entities.set(index, originalEntity);

            logEvent(decorator.getDecoratorName()
                    + " effect ended for "
                    + originalEntity.getClass().getSimpleName());

            worldChanged.signalAll();
            notifyObservers();
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Removes all dead entities from the environment.
     */
    public void removeDeadEntities() {
        lock.lock();

        try {
            List<AbstractEntity> deadEntities = new ArrayList<>();

            for (AbstractEntity entity : entities) {
                if (!entity.getAlive()) {
                    deadEntities.add(entity);
                }
            }

            boolean removed = entities.removeAll(deadEntities);

            if (removed) {
                for (AbstractEntity entity : deadEntities) {
                    logEvent(getInteractionEntity(entity).getClass().getSimpleName()
                            + " removed from environment");
                }

                worldChanged.signalAll();
                notifyObservers();
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns a copy of all entities in the environment.
     *
     * @return copied list of entities
     */
    public List<AbstractEntity> getEntities() {
        lock.lock();

        try {
            return new ArrayList<>(entities);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns the entity located at a specific position.
     *
     * @param position position to check
     * @return entity at the position or null
     */
    public AbstractEntity getEntityAt(Position position) {
        lock.lock();

        try {
            if (position == null) {
                return null;
            }

            for (AbstractEntity entity : entities) {
                if (entity.getAlive() && entity.getPosition().equals(position)) {
                    return entity;
                }
            }

            return null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Clears all entities from the environment.
     */
    public void clear() {
        lock.lock();

        try {
            entities.clear();
            worldChanged.signalAll();
            notifyObservers();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Adds an observer to receive environment updates.
     *
     * @param observer observer to add
     */
    public void addObserver(EnvironmentObserver observer) {
        lock.lock();

        try {
            if (observer != null && !observers.contains(observer)) {
                observers.add(observer);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Removes an observer from the environment.
     *
     * @param observer observer to remove
     */
    public void removeObserver(EnvironmentObserver observer) {
        lock.lock();

        try {
            observers.remove(observer);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Notifies all environment observers safely on the Swing event thread.
     */
    public void notifyObservers() {
        List<EnvironmentObserver> snapshot;

        lock.lock();

        try {
            snapshot = new ArrayList<>(observers);
        } finally {
            lock.unlock();
        }

        Runnable task = () -> {
            for (EnvironmentObserver observer : snapshot) {
                observer.onEnvironmentChanged();
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    /**
     * Checks whether a position is one of the predefined sleeping positions.
     *
     * @param position position to check
     * @return true if the position is one of the four map corners
     */
    public boolean isSleepingPosition(Position position) {
        if (position == null) {
            return false;
        }

        boolean topLeft = position.getRow() == 0 && position.getCol() == 0;
        boolean topRight = position.getRow() == 0 && position.getCol() == cols - 1;
        boolean bottomLeft = position.getRow() == rows - 1 && position.getCol() == 0;
        boolean bottomRight = position.getRow() == rows - 1 && position.getCol() == cols - 1;

        return topLeft || topRight || bottomLeft || bottomRight;
    }

    /**
     * Returns the number of rows in the environment.
     *
     * @return row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns in the environment.
     *
     * @return column count
     */
    public int getCols() {
        return cols;
    }
}