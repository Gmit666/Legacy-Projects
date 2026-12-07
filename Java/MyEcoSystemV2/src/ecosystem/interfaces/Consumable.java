package ecosystem.interfaces;

import ecosystem.entities.animals.Animal;

/**
 * Marks an object that can be consumed for nutrition.
 */
public interface Consumable {
    /**
     * Entity that can be consumed.
     *
     * @return
     */
    int getNutritionValue();
    void onConsume();
}
