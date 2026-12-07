package ecosystem.decorators;

import ecosystem.core.Environment;
import ecosystem.entities.LivingEntity;

/**
 * Decorator Pattern.
 * Applies a poison effect that removes energy from a living entity for a limited number of actions.
 */
public class PoisonedDecorator extends EntityDecorator {

    private static final int POISON_DAMAGE = 5;

    /**
     * Creates a poisoned decorator.
     *
     * @param decoratedEntity entity that receives poison
     */
    public PoisonedDecorator(LivingEntity decoratedEntity) {
        super(decoratedEntity);
    }

    /**
     * Applies poison damage after the decorated entity acts.
     *
     * @param environment simulation environment
     */
    @Override
    protected void applyEffect(Environment environment) {
        loseEnergy(POISON_DAMAGE);

        environment.logEvent(getDecoratedEntity().getClass().getSimpleName()
                + " lost "
                + POISON_DAMAGE
                + " energy from poison");

        if (!getDecoratedEntity().getAlive()) {
            environment.logEvent(getDecoratedEntity().getClass().getSimpleName()
                    + " died from poison");
        }
    }

    /**
     * Returns the effect name.
     *
     * @return effect name
     */
    @Override
    public String getDecoratorName() {
        return "Poisoned";
    }
}