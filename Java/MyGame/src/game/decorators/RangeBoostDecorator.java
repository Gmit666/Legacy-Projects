// file: game/combat/decorators/RangeBoostDecorator.java
package game.decorators;

import game.combat.Combatant;
import game.combat.RangedFighter;
import game.map.Position;

/**
 * Increases a RangedFighter’s range by a fixed amount.
 */
public class RangeBoostDecorator extends CombatantDecorator implements RangedFighter {
    private final int extraRange;

    public RangeBoostDecorator(RangedFighter inner, int extraRange) {
        super((Combatant)inner);
        this.extraRange = extraRange;
    }

    @Override
    public int getRange() {
        return ((RangedFighter)inner).getRange() + extraRange;
    }

    @Override
    public boolean isInRange(Position self, Position target) {
        return ((RangedFighter)inner).isInRange(self, target);
    }

    @Override
    public void fightRanged(Combatant target) {
        ((RangedFighter)inner).fightRanged(target);
    }
}
