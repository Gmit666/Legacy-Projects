// file: game/combat/decorators/EnragedEnemyDecorator.java
package game.decorators;

import game.combat.Combatant;

/**
 * Enemy deals extra power when its health drops below a threshold.
 */
public class EnragedEnemyDecorator extends CombatantDecorator {
    private final int threshold;
    private final int bonus;

    public EnragedEnemyDecorator(Combatant inner, int threshold, int bonus) {
        super(inner);
        this.threshold = threshold;
        this.bonus     = bonus;
    }

    @Override
    public int getPower() {
        return inner.getHealth() < threshold
                ? inner.getPower() + bonus
                : inner.getPower();
    }
}
