package game.Driver;

import game.characters.*;
import game.combat.*;
import game.core.GameEntity;
import game.engine.Controller;
import game.engine.GameWorld;
import game.gui.CombatEffects;
import game.gui.Messages;
import game.gui.MyGui;
import game.gui.SoundManager;
import game.map.GameMap;
import game.map.Position;
import game.gui.MyGui.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class CommonUtil {

//    public static void UsePotion(Scanner scanner, PlayerCharacter playerCharacter) {
//        System.out.println(playerCharacter.getInventory());
//        Message.ChoosePotion();
//        int listsize = playerCharacter.getInventory().getSize();
//        int choosePotion = 0;
//        do{
//            choosePotion = scanner.nextInt();
//            if(choosePotion < 0 || choosePotion >= listsize)
//            {
//                Message.InvalidOption();
//            }
//        }while (choosePotion < 0 || choosePotion >= listsize);
//        playerCharacter.usePotion();
//    }

    public static void switchElement(Mage mage, int element)
    {
        MagicElement current = mage.getElement(),next = null;
        while(current == next || next == null)
        {
            switch (element) {
                case 1: {
                    next = MagicElement.FIRE;
                    break;
                }
                case 2: {
                    next = MagicElement.ICE;
                    break;
                }
                case 3: {
                    next = MagicElement.LIGHTNING;
                    break;
                }
                case 4: {
                    next = MagicElement.ACID;
                    break;
                }
                default: {
                    Messages.InvalidOption();
                    break;
                }
            }
        }
        mage.changeElement(next);
    }

    /**
     * bound is exclusive.
     * @param bound
     * @return random Int number between 0 and bound
     */
    public static int getRandomInt(int bound) {
        return new Random().nextInt(bound);
    }

    public static boolean SetVisible(boolean visible){
        return visible;
    }
    public static boolean isCriticalHit(int chance)
    {
        int rand = getRandomInt(100);
        if(rand < chance)
        {
            Messages.CriticalHit();
            return true;
        }
        return false;
    }
    public static boolean isInRange(Position self, Position target, int range) {
        int distance = self.distanceTo(target);
        // allow anywhere up to range, not exactly at range
        return distance <= range;
    }
    public static boolean isInMeleeRange(Position self, Position target) {

        return self.distanceTo(target) == 1;
    }

    public static void fightClose(Combatant self,Combatant target) {
        if (self instanceof GameEntity selfEntity &&target instanceof GameEntity entityTarget) {
            if (isInMeleeRange(selfEntity.getPosition(), entityTarget.getPosition())) {
                int damage = self.getPower();
                boolean critFlag = false;
                if(self instanceof PhysicalAttacker PA)
                {
                    if(PA.isCriticalHit())
                    {
                        critFlag = true;
                        damage *= 1.5;
                    }
                }
                CombatEffects.getInstance().showFloatingDamage(entityTarget.getPosition(), damage, critFlag);
                Messages.showAttackHit(self, damage);
                target.receiveDamage(damage, self);
            }
        }
    }
    public static double calculateMagicDamage(Combatant self,Combatant target) {
        double dmg = self.getPower() * 1.5;
        if(target instanceof MagicAttacker entityTarget) {
            if(self instanceof MagicAttacker selfMagicAttacker)
            {
                if(CommonUtil.isElementStrongerThan(selfMagicAttacker,entityTarget))
                {
                    dmg *= 1.2;
                }
                if(CommonUtil.isElementStrongerThan(entityTarget, selfMagicAttacker))
                {
                    dmg *= 0.8;
                }
            }

        }
        return dmg;
    }
    public static void fightRangedMagic(Combatant self, Combatant target) {
        if(self instanceof GameEntity selfEntity)
        {
            if(target instanceof GameEntity enemyEntity)
            {
                if(isInRange(selfEntity.getPosition(),enemyEntity.getPosition(),2))
                {
                    double dmg = calculateMagicDamage(self,target);
                    int dmgInt = (int) dmg;
                    CombatEffects.getInstance().showFloatingDamage(enemyEntity.getPosition(), dmgInt, false);
                    Messages.showAttackHit(self,dmgInt);
                    target.receiveDamage(dmgInt, self);
                }
            }
        }
    }
    /**
     * Fire > Ice , Fire < Acid
     * Ice > Lightning , Ice < Fire
     * Lightning > Acid , Lightning < Ice
     * Acid > Fire , Acid < Lightning
     * @param self
     * @param other
     * @return true if self element is stronger than other.
     */
    public static boolean isElementStrongerThan(MagicAttacker self, MagicAttacker other) {
        switch (self.getElement()) {
            case FIRE: {
                if (other.getElement() == MagicElement.ICE) {
                    return true;
                }
                if (other.getElement() == MagicElement.ACID) {
                    return false;
                }
            }
            case ICE: {
                if (other.getElement() == MagicElement.LIGHTNING) {
                    return true;
                }
                if (other.getElement() == MagicElement.FIRE) {
                    return false;
                }
            }
            case LIGHTNING: {
                if (other.getElement() == MagicElement.ACID) {
                    return true;
                }
                if (other.getElement() == MagicElement.ICE) {
                    return false;
                }
            }
            case ACID: {
                if (other.getElement() == MagicElement.FIRE) {
                    return true;
                }
                if (other.getElement() == MagicElement.LIGHTNING) {
                    return false;
                }
            }
            default:{
                return false;
            }
        }
    }
    public static Enemy selectRangedTarget(Scanner scanner, PlayerCharacter player) {
        if (!(player instanceof RangedFighter ranged)) {
            System.out.println("You can't perform a ranged attack right now.");
            return null;
        }

        Position pPos = player.getPosition();
        List<Enemy> choices = new ArrayList<>();
        for (Object obj : GameWorld.getInstance().getEnemies()) {
            if (obj instanceof Enemy e) {
                Position ePos = e.getPosition();
                int dx = ePos.getCol() - pPos.getCol();
                int dy = ePos.getRow() - pPos.getRow();
                // only straight-line within 2 cells
                if ((dx == 0 && Math.abs(dy) <= 2) ||
                        (dy == 0 && Math.abs(dx) <= 2)) {
                    if (hasLineOfSight(pPos, ePos)) {
                        choices.add(e);
                    }
                }
            }
        }

        if (choices.isEmpty()) {
            System.out.println("No targets in range or clear line of sight.");
            return null;
        }

        int maxChoices = Math.min(4, choices.size());
        System.out.println("Select your target:");
        for (int i = 0; i < maxChoices; i++) {
            Enemy e = choices.get(i);
            System.out.printf("%d) %s (HP: %d)%n",
                    i + 1,
                    e.getClass().getSimpleName(),
                    e.getHealth());
        }

        int pick;
        do {
            System.out.printf("Enter choice (1–%d): ", maxChoices);
            while (!scanner.hasNextInt()) scanner.next();
            pick = scanner.nextInt();
        } while (pick < 1 || pick > maxChoices);

        return choices.get(pick - 1);
    }

    /**
     * Returns false if there’s a wall or any other enemy between from→to.
     */
    private static boolean hasLineOfSight(Position from, Position to) {
        GameMap map = GameMap.getInstance();
        int dx = Integer.compare(to.getCol(), from.getCol());
        int dy = Integer.compare(to.getRow(), from.getRow());
        Position step = new Position(from.getRow() + dy, from.getCol() + dx);

        while (!step.equals(to)) {
            // wall blocks
            if (!map.canMoveTo(step)) return false;
            // another enemy blocks
            for (Object blocker : GameWorld.getInstance().getEnemies()) {
                if(blocker instanceof GameEntity gameEntity)
                {
                    if (gameEntity.getPosition().equals(step)) {
                        return false;
                    }
                }

            }
            step = new Position(step.getRow() + dy, step.getCol() + dx);
        }
        return true;
    }

    public static int ThrowStone(Enemy enemy, GameEntity playerEntity)
    {
        int dmg = 0;

            if(enemy instanceof Goblin goblin)
            {
                SoundManager.playSound("Goblin_Laugh.wav");
                Messages.GoblinThrow();
                dmg = goblin.fightRanged();

            }
            if (enemy instanceof Orc orc)
            {
                SoundManager.playSound("Orc_Hit.wav");
                Messages.OrcThrow();
                dmg = orc.fightRanged();

            }

        return dmg;
    }
    public static void fightRangedClose(Combatant self, Combatant target) {
        Messages.UnOptimalRange();
        if(self instanceof GameEntity selfEntity)
        {
            if(self instanceof Archer archer)
            {
                SoundManager.playSound("Arrow_Hit.wav");
                if (target instanceof Enemy entityTarget) {

                    double evasionChance = archer.calculateEvasionChance(entityTarget);
                    double originalEvasionChance = entityTarget.getEvasionChance();
                    boolean critFlag = false;
                    entityTarget.setEvasionChance(evasionChance);
                    int damage = (int)(self.getPower() * 0.8);
                    if(isCriticalHit(10))
                    {
                        damage *= 1.5;
                        critFlag = true;
                    }
                    Messages.showAttackHit(self,damage);
                    CombatEffects.getInstance().showFloatingDamage(entityTarget.getPosition(), damage, critFlag);
                    target.receiveDamage(damage, self);
                    entityTarget.setEvasionChance(originalEvasionChance);
                }
                return;
            }
            if(self instanceof Mage mage)
            {
                SoundManager.playSound("Mage_Hit.wav");
                if (target instanceof Enemy entityTarget)
                {
                    double dmg = calculateMagicDamage(self,target) * 0.8;
                    int dmgInt = (int) dmg;
                    Messages.showAttackHit(self,dmgInt);
                    CombatEffects.getInstance().showFloatingDamage(entityTarget.getPosition(), dmgInt, false);
                    target.receiveDamage(dmgInt, self);
                    return;
                }

            }
        }

    }

    public static double calculateEvasionChance(Archer archer,AbstractCharacter abstractDefender) {
        double NewEvasionChance = abstractDefender.getEvasionChance() * (1 - archer.getAccuracy());
        return NewEvasionChance;
    }
}
