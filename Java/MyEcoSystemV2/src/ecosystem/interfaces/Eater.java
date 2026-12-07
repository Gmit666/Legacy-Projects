package ecosystem.interfaces;

import ecosystem.entities.animals.Animal;

/**
 * Marks an object that can consume another object.
 */
public interface Eater {
    /**
     * LivingEntity that can eat other LivingEntity
     */
    boolean eat(Consumable target);
}
