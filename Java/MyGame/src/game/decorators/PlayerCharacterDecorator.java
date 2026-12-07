package game.decorators;

import game.characters.PlayerCharacter;
import game.combat.*;
import game.core.Inventory;
import game.items.GameItem;
import game.map.Position;
import java.util.List;
import java.util.ArrayList;

/**
 * Adapter that wraps a Combatant into a PlayerCharacter,
 * delegating combat behaviors to the decorated instance
 * while preserving GUI/state methods on the original base.
 */
public class PlayerCharacterDecorator extends PlayerCharacter
        implements MeleeFighter, RangedFighter, PhysicalAttacker, MagicAttacker {

    private final PlayerCharacter basePlayer;
    private final Combatant decorated;

    public PlayerCharacterDecorator(PlayerCharacter basePlayer, Combatant decorated) {
        super(basePlayer.getName());
        this.basePlayer = basePlayer;
        this.decorated = decorated;

        // copy inventory items (snapshot to avoid concurrent modification)
        List<GameItem> itemsSnapshot = new ArrayList<>(basePlayer.getInventory().getItems());
        for (GameItem item : itemsSnapshot) {
            addToInventory(item);
        }
        // copy treasure points
        updateTreasurePoint(basePlayer.getTreasurePoints());
        // sync health & power
        super.setHealth(decorated.getHealth());
        super.setPower(decorated.getPower());
    }

    /**
     * Unwrap to the original PlayerCharacter.
     */
    public PlayerCharacter getBasePlayer() {
        return basePlayer;
    }

    // --- GUI/state delegation ---
    @Override
    public void setVisible(boolean v) {
        super.setVisible(v);
        if (basePlayer != null) {
            basePlayer.setVisible(v);
        }
    }

    @Override
    public boolean isVisible() {
        return super.isVisible();
    }

    @Override public String getDisplaySymbol()            { return basePlayer.getDisplaySymbol(); }
    @Override public String getName()                     { return basePlayer.getName(); }
    @Override public Position getPosition()               { return basePlayer.getPosition(); }
    @Override public Position setPosition(Position p)     { return basePlayer.setPosition(p); }

    // --- Inventory / treasure delegation ---
    @Override public Inventory getInventory()             { return basePlayer.getInventory(); }
    @Override public boolean addToInventory(GameItem i)   { return basePlayer.addToInventory(i); }
    @Override public int getTreasurePoints()              { return basePlayer.getTreasurePoints(); }
    @Override public boolean updateTreasurePoint(int amt) { return basePlayer.updateTreasurePoint(amt); }

    // --- Combatant delegation ---
    @Override public int getHealth()                      { return decorated.getHealth(); }
    @Override public boolean setHealth(int v)             { return decorated.setHealth(v); }
    @Override public boolean receiveDamage(int a, Combatant s) { return decorated.receiveDamage(a, s); }
    @Override public boolean heal(int a)                  { return decorated.heal(a); }
    @Override public boolean isDead()                     { return decorated.isDead(); }
    @Override public boolean tryEvade()                   { return decorated.tryEvade(); }
    @Override public int getPower()                       { return decorated.getPower(); }
    @Override public int getMaxHealth()                   { return decorated.getMaxHealth(); }

    // --- MeleeFighter ---
    @Override
    public void fightClose(Combatant t) {
        Combatant inner = getRawDecorated();
        if (inner instanceof MeleeFighter mf) {
            mf.fightClose(t);
        }
    }
    @Override
    public boolean isInMeleeRange(Position s, Position t) {
        Combatant inner = getRawDecorated();
        if (inner instanceof MeleeFighter mf) {
            return mf.isInMeleeRange(s, t);
        }
        return false;
    }

    // --- RangedFighter ---
    @Override
    public void fightRanged(Combatant t) {
        Combatant inner = getRawDecorated();
        if (inner instanceof RangedFighter rf) {
            rf.fightRanged(t);
        } else if (basePlayer instanceof RangedFighter bf) {
            bf.fightRanged(t);
        }
    }
    @Override
    public int getRange() {
        Combatant inner = getRawDecorated();
        if (inner instanceof RangedFighter rf) {
            return rf.getRange();
        } else if (basePlayer instanceof RangedFighter bf) {
            return bf.getRange();
        }
        return 0;
    }
    @Override
    public boolean isInRange(Position s, Position t) {
        Combatant inner = getRawDecorated();
        if (inner instanceof RangedFighter rf) {
            return rf.isInRange(s, t);
        } else if (basePlayer instanceof RangedFighter bf) {
            return bf.isInRange(s, t);
        }
        return false;
    }

    // --- PhysicalAttacker ---
    @Override public void attack(Combatant t)             { getRawPhysicalAttacker().attack(t); }
    @Override public boolean isCriticalHit()              { return getRawPhysicalAttacker().isCriticalHit(); }

    // --- MagicAttacker ---
    @Override
    public double calculateMagicDamage(Combatant t) {
        MagicAttacker ma = getRawMagicAttacker();
        return ma.calculateMagicDamage(t);
    }

    @Override
    public void castSpell(Combatant t) {
        MagicAttacker ma = getRawMagicAttacker();
        ma.castSpell(t);
    }

    @Override
    public MagicElement getElement() {
        MagicAttacker ma = getRawMagicAttacker();
        return ma.getElement();
    }

    @Override
    public boolean isElementStrongerThan(MagicAttacker o) {
        MagicAttacker ma = getRawMagicAttacker();
        return ma.isElementStrongerThan(o);
    }

    @Override
    public PlayerCharacter copy() {
        return new PlayerCharacterDecorator(basePlayer.copy(), decorated);
    }

    // --- Helpers ---
    public Combatant getRawDecorated() {
        Combatant raw = decorated;
        while (raw instanceof CombatantDecorator deco) {
            raw = deco.getDecoratedCombatant();
        }
        return raw;
    }

    private PhysicalAttacker getRawPhysicalAttacker() {
        Combatant raw = getRawDecorated();
        if (raw instanceof PhysicalAttacker pa) return pa;
        throw new IllegalStateException("Wrapped combatant is not a PhysicalAttacker: " + raw.getClass().getName());
    }

    private MagicAttacker getRawMagicAttacker() {
        Combatant raw = getRawDecorated();
        if (raw instanceof MagicAttacker ma) return ma;
        throw new IllegalStateException("Wrapped combatant is not a MagicAttacker: " + raw.getClass().getName());
    }
}
