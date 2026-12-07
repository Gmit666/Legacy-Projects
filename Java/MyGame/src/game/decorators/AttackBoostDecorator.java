// file: game/combat/decorators/AttackBoostDecorator.java
package game.decorators;

import game.combat.Combatant;

/**
 * Increases a combatant’s power by a fixed bonus.
 */
public class AttackBoostDecorator extends CombatantDecorator {
    private final int bonus;

    public AttackBoostDecorator(Combatant inner, int bonus) {
        super(inner);
        this.bonus = bonus;
    }

    @Override
    public int getPower() {
        return inner.getPower() + bonus;
    }
}
