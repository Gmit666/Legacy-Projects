package game.builder;

import game.characters.Warrior;
import game.characters.Archer;
import game.characters.Mage;
import game.characters.PlayerCharacter;
import game.combat.Combatant;
import game.combat.RangedFighter;
import game.decorators.AttackBoostDecorator;
import game.decorators.ShieldDecorator;
import game.decorators.RangeBoostDecorator;
import game.decorators.PlayerCharacterDecorator;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class PlayerBuilder {
    private final String className;
    private final String playerName;
    private final List<Function<Combatant, Combatant>> decorators = new ArrayList<>();

    public PlayerBuilder(String className, String playerName) {
        this.className  = className;
        this.playerName = playerName;
    }

    /**
     * Schedule an attack boost on build.
     */
    public PlayerBuilder withAttackBoost(int bonus) {
        decorators.add(pc -> new AttackBoostDecorator(pc, bonus));
        return this;
    }

    /**
     * Schedule a shield on build.
     */
    public PlayerBuilder withShield(float reduction) {
        decorators.add(pc -> new ShieldDecorator(pc, reduction));
        return this;
    }

    /**
     * Schedule extra range on build, applied to the underlying ranged fighter.
     */
    public PlayerBuilder withRangeBoost(int extra) {
        decorators.add(pc -> {
            // unwrap to the original component
            Combatant unwrapped = pc;
            while (unwrapped instanceof game.decorators.CombatantDecorator deco) {
                unwrapped = deco.getDecoratedCombatant();
            }
            if (!(unwrapped instanceof RangedFighter rf)) {
                throw new IllegalArgumentException("Range boost only works on ranged fighters");
            }
            return new RangeBoostDecorator(rf, extra);
        });
        return this;
    }

    /**
     * Build and return a PlayerCharacter (with decorators wrapped via adapter).
     */
    public PlayerCharacter build() {
        // 1) Create the raw PlayerCharacter
        PlayerCharacter base;
        switch (className) {
            case "Warrior": base = new Warrior(playerName); break;
            case "Archer" : base = new Archer(playerName);  break;
            case "Mage"   : base = new Mage(playerName);    break;
            default: throw new IllegalArgumentException("Unknown class: " + className);
        }

        // 2) Apply each decorator to a Combatant reference
        Combatant decorated = base;
        for (Function<Combatant, Combatant> wrap : decorators) {
            decorated = wrap.apply(decorated);
        }

        // 3) If nothing was decorated, return raw
        if (decorated == base) {
            return base;
        }

        // 4) Otherwise wrap in our adapter so it still is a PlayerCharacter
        return new PlayerCharacterDecorator(base, decorated);
    }
}
