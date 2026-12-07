package ecosystem.entities.animals;

import ecosystem.behaviors.CarnivoreBehaviour;
import ecosystem.behaviors.ChaseMovement;
import ecosystem.core.Environment;
import ecosystem.interfaces.Consumable;

/**
 * Represents a carnivore animal in the ecosystem.
 */
public class Lion extends Animal {

    /**
     * Creates a new Lion instance.
     */
    public Lion() {
        super('L', 100, new ChaseMovement(), new CarnivoreBehaviour());
    }

}
