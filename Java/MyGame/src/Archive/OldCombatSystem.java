package Archive;


import game.Driver.CommonUtil;
import game.characters.Enemy;
import game.characters.Mage;
import game.characters.PlayerCharacter;
import game.combat.Combatant;
import game.combat.MagicAttacker;
import game.combat.MeleeFighter;
import game.combat.RangedFighter;
import game.core.GameEntity;

import java.util.Scanner;

public class OldCombatSystem {
    public static int PlayerTurn(Scanner scanner, PlayerCharacter player)
    {
        int choice = 0;
        if(player instanceof MeleeFighter MeleeAttacker || player instanceof RangedFighter RangedAttacker)
        {
            do{
                OldMessage.ChooseOptionInterface(1);
                choice = scanner.nextInt();
            }while (choice <= 0 ||choice > 2);

        }
        else{
            do{
                OldMessage.ChooseOptionInterface(2);
                choice = scanner.nextInt();
            }while (choice <= 0 ||choice > 2);
        }
        return choice;
    }

    public enum PlayerCombatChoices{
        Attack
        ,UsePotion
        ,SwitchElement
    }
    public static void resolveCombat(Combatant attacker, Combatant defender, PlayerCombatChoices choice) {
            if (attacker instanceof GameEntity aE && defender instanceof GameEntity dE) {
                boolean actiondone = false;
                boolean hit = false;
                //Message.BattleStatus(attacker, defender);
                if(attacker instanceof PlayerCharacter Pc)
                {
                    switch (choice) {
                        case Attack:
                        {
                            if (attacker instanceof MeleeFighter MeleeAttacker)//Warrior,Goblin,Orc
                            {
                                OldMessage.showAttackAttempt(attacker);
                                if (MeleeAttacker.isInMeleeRange(aE.getPosition(), dE.getPosition()) && !actiondone) {
                                    if (!defender.tryEvade()) {
                                        MeleeAttacker.fightClose(defender);
                                        //Attack hit
                                        hit = true;
                                    }
                                    actiondone = true;
                                }
                                if(!hit)
                                {
                                    //Attack miss
                                    OldMessage.showAttackMiss(attacker);
                                }
                            }
                            if (attacker instanceof RangedFighter RangedAttacker)//Archer
                            {
                                OldMessage.showAttackAttempt(attacker);
                                if (RangedAttacker.isInRange(aE.getPosition(), dE.getPosition()) && !actiondone) {
                                    if (!defender.tryEvade()) {
                                        RangedAttacker.fightRanged(defender);
                                        //Attack hit
                                        hit = true;
                                    }
                                    actiondone = true;
                                } else if (Pc.getPosition().distanceTo(dE.getPosition()) == 1 && !actiondone) {
                                    if (!defender.tryEvade()) {
                                        CommonUtil.fightRangedClose(attacker,defender);
                                        //Attack hit
                                        hit = true;
                                    }
                                    actiondone = true;
                                }
                                if(!hit)
                                {
                                    //Attack miss
                                    OldMessage.showAttackMiss(attacker);
                                }
                            }
                            if (attacker instanceof MagicAttacker MagicalAttacker && attacker instanceof RangedFighter RF)//Mage
                            {
                                OldMessage.showAttackAttempt(attacker);
                                if (RF.isInRange(aE.getPosition(), dE.getPosition()) && !actiondone) {
                                    if (!defender.tryEvade()) {
                                        MagicalAttacker.castSpell(defender);
                                        //Attack hit
                                        hit = true;
                                    }
                                    actiondone = true;
                                }else if (Pc.getPosition().distanceTo(dE.getPosition()) == 1 && !actiondone) {
                                    if (!defender.tryEvade()) {
                                        CommonUtil.fightRangedClose(attacker,defender);
                                        //Attack hit
                                        hit = true;
                                    }
                                    actiondone = true;
                                }
                                if(!hit)
                                {
                                    //Attack miss
                                    OldMessage.showAttackMiss(attacker);
                                }
                            }
                            break;
                        }
                        case UsePotion:
                        {
                            actiondone = true;
                        }
                        case SwitchElement:
                        {
                            int num = CommonUtil.getRandomInt(3);
                            if(Pc instanceof Mage mage)
                            {
                                CommonUtil.switchElement(mage,num);
                                actiondone = true;
                            }
                            break;
                        }
                        default:
                        {
                            actiondone = false;
                            OldMessage.InvalidOption();
                            break;
                        }
                    }

                }
                if(attacker instanceof Enemy enemy)
                {
                    //Dragon
                    if (attacker instanceof MeleeFighter MF && attacker instanceof MagicAttacker MA && attacker instanceof RangedFighter RF) {
                        if (MF.isInMeleeRange(aE.getPosition(), dE.getPosition()) && !actiondone) {
                            OldMessage.showAttackAttempt(attacker);
                            if (!defender.tryEvade()) {
                                MF.fightClose(defender);
                                hit = true;
                                //Attack hit
                            }
                            actiondone = true;
                            if(!hit)
                            {
                                //Attack miss
                                OldMessage.showAttackMiss(attacker);
                            }
                        }
                        if (RF.isInRange(aE.getPosition(), dE.getPosition()) && !actiondone) {
                            OldMessage.showAttackAttempt(attacker);
                            if (!defender.tryEvade()) {
                                RF.fightRanged(defender);
                                hit = true;
                                //Attack hit
                            }
                            if(!hit)
                            {
                                //Attack miss
                                OldMessage.showAttackMiss(attacker);
                            }
                            actiondone = true;
                        }
                    }
                    if (attacker instanceof MeleeFighter MeleeAttacker)//Goblin,Orc
                    {
                        if (MeleeAttacker.isInMeleeRange(aE.getPosition(), dE.getPosition()) && !actiondone) {
                            OldMessage.showAttackAttempt(attacker);
                            if (!defender.tryEvade()) {
                                MeleeAttacker.fightClose(defender);
                                hit = true;
                                //Attack hit
                            }
                            if(!hit)
                            {
                                //Attack miss
                                OldMessage.showAttackMiss(attacker);
                            }
                            actiondone = true;
                        }
                        else if (!actiondone && enemy.getPosition().distanceTo(dE.getPosition()) == 2 ) {
                            int dmg = CommonUtil.ThrowStone(enemy,aE);
                            if (!defender.tryEvade()) {
                                defender.receiveDamage(dmg, attacker);
                                hit = true;
                                //Attack hit
                            }
                            if(!hit)
                            {
                                //Attack miss
                                OldMessage.showAttackMiss(attacker);
                            }
                            actiondone = true;
                        }

                    }

                }
                if(!actiondone)
                {
                    resolveCombat(attacker, defender,choice);
                }
            }

        if (!attacker.isDead() && !defender.isDead())
        {
            resolveCombat(defender, attacker,choice);
        }
    }
}