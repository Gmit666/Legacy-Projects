package game.combat;

import game.map.*;

public interface RangedFighter {
    void fightRanged(Combatant target);
    int getRange();
    boolean isInRange(Position self, Position target);
}
