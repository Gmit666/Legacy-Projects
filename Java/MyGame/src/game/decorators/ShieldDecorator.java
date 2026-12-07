// file: game/combat/decorators/ShieldDecorator.java
package game.decorators;

import game.combat.Combatant;

/**
 * Reduces incoming damage by a percentage.
 */
public class ShieldDecorator extends CombatantDecorator {
    private final float reduction;  // e.g. 0.2f for 20%

    public ShieldDecorator(Combatant inner, float reduction) {
        super(inner);
        this.reduction = reduction;
    }

    @Override
    public boolean receiveDamage(int amount, Combatant source) {
        int reduced = amount - Math.round(amount * reduction);
        return inner.receiveDamage(reduced, source);
    }
}
