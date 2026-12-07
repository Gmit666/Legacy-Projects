package ecosystem.entities.animals;

import ecosystem.behaviors.EscapeMovement;
import ecosystem.behaviors.HerbivoreBehaviour;
import ecosystem.interfaces.EdibleByCarnivore;

/**
 * Represents a herbivore animal in the ecosystem.
 */
public class Deer extends Animal implements EdibleByCarnivore {
    /**
     * Creates a new Deer instance.
     */
    public Deer() {
        super('D',70,new EscapeMovement(),new HerbivoreBehaviour());
    }

}
