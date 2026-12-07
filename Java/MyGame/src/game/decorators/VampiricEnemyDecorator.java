// file: game/combat/decorators/VampiricEnemyDecorator.java
package game.decorators;

import game.combat.Combatant;
import game.combat.PhysicalAttacker;

/**
 * Enemy heals a fraction of its damage dealt back to itself.
 */
public class VampiricEnemyDecorator extends CombatantDecorator implements PhysicalAttacker {
    private final float lifesteal;  // e.g. 0.2f == 20% lifesteal

    public VampiricEnemyDecorator(PhysicalAttacker inner, float lifesteal) {
        super((Combatant) inner);   // call the one-arg parent constructor
        this.lifesteal = lifesteal; // keep your lifesteal field here
    }



    @Override
    public void attack(Combatant target) {
        // delegate attack
        ((PhysicalAttacker)inner).attack(target);
        // get damage from the underlying Combatant
        int dmg = inner.getPower();
        // heal by negative damage
        inner.receiveDamage(-Math.round(dmg * lifesteal), inner);
    }

    @Override
    public boolean isCriticalHit() {
        return ((PhysicalAttacker)inner).isCriticalHit();
    }
}
