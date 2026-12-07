package ecosystem.entities.resources;

import ecosystem.interfaces.Consumable;

/**
 * Represents a consumable water resource.
 */
public class Water extends Resource implements Consumable {

    /**
     * Creates a new Water instance.
     */
    public Water() {
        super('W');
    }

    /**
     * Returns the nutrition value of this object.
     * @return result of the operation
     */
    @Override
    public int getNutritionValue() {
        return 100;
    }

    /**
     * Handles what happens when this object is consumed.
     */
    @Override
    public void onConsume() {
    }

}
