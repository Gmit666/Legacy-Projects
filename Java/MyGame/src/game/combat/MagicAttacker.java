package game.combat;

public interface MagicAttacker {
    double calculateMagicDamage(Combatant target);
    void castSpell(Combatant target);
    MagicElement getElement();
    boolean isElementStrongerThan(MagicAttacker other);

}
