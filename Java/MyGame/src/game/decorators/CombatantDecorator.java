package game.decorators;

import game.combat.Combatant;
import game.core.GameEntity;
import game.map.Position;

/**
 * Base decorator for Combatant + GameEntity.
 */
public abstract class CombatantDecorator implements Combatant, GameEntity {
    protected final Combatant inner;

    /**
     * Wraps the given Combatant.
     */
    public CombatantDecorator(Combatant inner) {
        this.inner = inner;
    }

    /**
     * Returns the wrapped Combatant (for unwrapping).
     */
    public Combatant getDecoratedCombatant() {
        return inner;
    }

    // --- Combatant implementation ---
    @Override public int getHealth()                       { return inner.getHealth(); }
    @Override public boolean setHealth(int v)              { return inner.setHealth(v); }
    @Override public boolean receiveDamage(int amt, Combatant src) { return inner.receiveDamage(amt, src); }
    @Override public boolean heal(int amt)                 { return inner.heal(amt); }
    @Override public boolean isDead()                      { return inner.isDead(); }
    @Override public int getPower()                        { return inner.getPower(); }
    @Override public boolean tryEvade()                    { return inner.tryEvade(); }
    @Override public int getMaxHealth()                    { return inner.getMaxHealth(); }

    // --- GameEntity implementation ---
    @Override public Position getPosition()                { return ((GameEntity)inner).getPosition(); }
    @Override public Position setPosition(Position p)      { return ((GameEntity)inner).setPosition(p); }
    @Override public void setVisible(boolean v)            { ((GameEntity)inner).setVisible(v); }
    @Override public boolean isVisible()                   { return ((GameEntity)inner).isVisible(); }
    @Override public String getDisplaySymbol()             { return ((GameEntity)inner).getDisplaySymbol(); }
}
