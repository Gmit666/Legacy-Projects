package game.combat;

import game.characters.Enemy;
import game.core.GameEntity;
import game.decorators.CombatantDecorator;
import game.decorators.PlayerCharacterDecorator;
import game.gui.Messages;
import game.Driver.CommonUtil;

public class CombatSystem {

    public enum PlayerCombatChoices {
        Attack,
        UsePotion,
        SwitchElement
    }

    // ───────────────────────────────────────────────────────────────────────────
    // TURN‐BASED GATING: only one enemy may hit per player‐action
    // ───────────────────────────────────────────────────────────────────────────
    private static final Object COMBAT_LOCK = new Object();
    private static boolean enemyHasAttackedThisTurn = false;

    /** Call from your GUI **before** the player takes any action each turn. */
    public static void resetEnemyAttacks() {
        synchronized (COMBAT_LOCK) {
            enemyHasAttackedThisTurn = false;
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // ENTRY POINT
    // ───────────────────────────────────────────────────────────────────────────
    public static void resolveCombat(Combatant attacker,
                                     Combatant defender,
                                     PlayerCombatChoices choice) {
        synchronized (COMBAT_LOCK) {
            // 1) Enforce “one attack per turn” for enemies
            if (attacker instanceof Enemy) {
                if (enemyHasAttackedThisTurn) {
                    return;
                }
                enemyHasAttackedThisTurn = true;
            }

            // 2) Unwrap stats‐decorators
            Combatant stats = attacker;
            while (stats instanceof CombatantDecorator deco) {
                stats = deco.getDecoratedCombatant();
            }
            if (stats instanceof PlayerCharacterDecorator pcd) {
                stats = pcd.getRawDecorated();
            }

            // 3) Need GameEntity for positions/effects
            if (!(attacker instanceof GameEntity aE) || !(defender instanceof GameEntity dE)) {
                return;
            }

            // 4) Dispatch to the correct handler
            if (attacker instanceof game.characters.PlayerCharacter
                    && choice == PlayerCombatChoices.Attack) {
                handlePlayerAttack(attacker, stats, aE, dE, defender);
            }
            else if (attacker instanceof Enemy enemy) {
                handleEnemyAttack(enemy, aE, dE, defender);
            }
        }
    }

    private static void handlePlayerAttack(Combatant attacker,
                                           Combatant stats,
                                           GameEntity aE,
                                           GameEntity dE,
                                           Combatant defender) {
        Messages.showAttackAttempt((game.characters.PlayerCharacter)attacker);
        boolean hit = false, done = false;
        int dist = aE.getPosition().distanceTo(dE.getPosition());

        // Melee
        if (!done && stats instanceof MeleeFighter mf
                && mf.isInMeleeRange(aE.getPosition(), dE.getPosition())) {
            if (!defender.tryEvade()) {
                mf.fightClose(defender);
                hit = true;
            }
            done = true;
        }

        // Ranged
        if (!done && stats instanceof RangedFighter rf) {
            if (rf.isInRange(aE.getPosition(), dE.getPosition())) {
                if (!defender.tryEvade()) {
                    rf.fightRanged(defender);
                    hit = true;
                }
                done = true;
            }
        }

        // Magic
        if (!done && stats instanceof MagicAttacker ma) {
            boolean inRange = dist == 1
                    || (stats instanceof RangedFighter r2
                    && r2.isInRange(aE.getPosition(), dE.getPosition()));
            if (inRange && !defender.tryEvade()) {
                ma.castSpell(defender);
                hit = true;
            }
            done = true;
        }

        if (!hit) Messages.showAttackMiss((game.characters.PlayerCharacter)attacker);
    }

    private static void handleEnemyAttack(Enemy enemy,
                                          GameEntity aE,
                                          GameEntity dE,
                                          Combatant defender) {
        Messages.showAttackAttempt(enemy);
        boolean hit = false, done = false;

        // Melee + Ranged for dual‐fighters
        if (enemy instanceof MeleeFighter mf && enemy instanceof RangedFighter rf) {
            if (mf.isInMeleeRange(aE.getPosition(), dE.getPosition())) {
                if (!defender.tryEvade()) {
                    mf.fightClose(defender);
                    hit = true;
                }
                done = true;
            } else if (!done && rf.isInRange(aE.getPosition(), dE.getPosition())) {
                if (!defender.tryEvade()) {
                    rf.fightRanged(defender);
                    hit = true;
                }
                done = true;
            }
        }
        // Pure melee + thrown‐stone fallback
        else if (enemy instanceof MeleeFighter mf2) {
            if (mf2.isInMeleeRange(aE.getPosition(), dE.getPosition())) {
                if (!defender.tryEvade()) {
                    mf2.fightClose(defender);
                    hit = true;
                }
                done = true;
            } else if (aE.getPosition().distanceTo(dE.getPosition()) == 2) {
                int dmg = CommonUtil.ThrowStone(enemy, aE);
                if (!defender.tryEvade()) {
                    Messages.showAttackHit(enemy, dmg);
                    defender.receiveDamage(dmg, enemy);
                    hit = true;
                }
                done = true;
            }
        }

        if (!hit) Messages.showAttackMiss(enemy);
    }
}
