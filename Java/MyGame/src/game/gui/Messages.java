package game.gui;

import game.characters.Enemy;
import game.characters.PlayerCharacter;
import game.combat.Combatant;
import game.combat.MagicElement;
import game.items.Potion;
import game.map.Position;

import javax.swing.*;

public class Messages {

    private static JTextArea logArea;
    private static java.util.concurrent.BlockingQueue<String> fileLogQueue;

    public static void setLogArea(JTextArea logArea) {
        Messages.logArea = logArea;
    }

    private static void appendToLog(String msg) {
        if (logArea != null) {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        } else {
            System.out.println(msg); // fallback
        }

        if (fileLogQueue != null) {
            fileLogQueue.add(msg);
        }
    }


    public static void showAttackAttempt(Combatant attacker) {
        appendToLog(getEntityLabel(attacker) + " is trying to attack!");
    }

    public static void showAttackHit(Combatant attacker, int damage) {
        appendToLog(getEntityLabel(attacker) + " hit for " + damage + " damage!");
    }

    public static void showAttackMiss(Combatant attacker) {
        appendToLog(getEntityLabel(attacker) + " missed the attack!");
    }

    public static void PickedPotion(Potion potion) {
        appendToLog("You picked up a " + potion.getClass().getSimpleName() + "!");
    }

    public static void EnemyDefeated(Enemy enemy) {
        appendToLog("You defeated the " + enemy.getClass().getSimpleName() + "!");
    }

    public static void YouWon() {
        appendToLog("You won!");
    }

    public static void InvalidOption() {
        appendToLog("Invalid option.");
    }

    public static void CriticalHit() {
        appendToLog("Critical hit!");
    }

    public static void GoblinThrow() {
        appendToLog("Goblin throws a stone!");
    }

    public static void OrcThrow() {
        appendToLog("Orc throws a boulder!");
    }

    public static void UnOptimalRange() {
        appendToLog("Unoptimal range. Damage is halved!");
    }

    public static void WrongMapSize() {
        appendToLog("Wrong map size. Map size must be greater than 10!");
    }

    public static void DisplayMessage(int message) {
        switch (message) {
            case 0 -> appendToLog("You are out of range.");
            case 1 -> appendToLog("You don't have enough power.");
            case 2 -> appendToLog("You don't have enough health.");
            case 3 -> appendToLog("You don't have enough mana.");
        }
    }

    public static void BattleStatus(Combatant A, Combatant B) {
        printStatus(A);
        printStatus(B);
    }

    private static void printStatus(Combatant c) {
        if (c instanceof PlayerCharacter pc) {
            appendToLog(String.format("Player: %s – Class: %s – HP: %d", pc.getName(), pc.getClass().getSimpleName(), pc.getHealth()));
        } else if (c instanceof Enemy e) {
            appendToLog(String.format("Enemy: %s – HP: %d", e.getClass().getSimpleName(), e.getHealth()));
        } else {
            appendToLog(String.format("Entity: %s – HP: %d", c.getClass().getSimpleName(), c.getHealth()));
        }
    }

    private static String getEntityLabel(Combatant c) {
        if (c instanceof PlayerCharacter pc) return "Player " + pc.getName();
        if (c instanceof Enemy e) return "Enemy " + e.getClass().getSimpleName();
        return c.getClass().getSimpleName();
    }

    public static void ElementChanged(MagicElement element) {
        appendToLog("You changed your element to " + element.name() + "!");
    }
    public static void TreasureCollcted(int amount)
    {
        appendToLog("You collected " + amount + " treasure!");
    }
    public static void PotionUsed(Potion potion)
    {
        appendToLog("You used a " + potion.getClass().getSimpleName() + "!");
    }
    public static void PotionDropped()
    {
        appendToLog("Health Potion dropped!");
    }
    public static void PowerPotionDropped()
    {
        appendToLog("Power Potion dropped!");
    }

    public static void BattleHasBegun() {
        appendToLog("Battle has begun!");
    }

    public static void BattleFinished() {
        appendToLog("Battle has finished!");
    }
    public static void CantMoveDuringCombat()
    {

        appendToLog("You cannot move during combat!");
    }
    public static void setFileLogQueue(java.util.concurrent.BlockingQueue<String> queue) {
        fileLogQueue = queue;
    }
    public static void EnemyMoved(Enemy enemy, Position pos) {
        if (fileLogQueue != null) {
            fileLogQueue.add(enemy.getClass().getSimpleName() + " moved to " + pos);
        }
    }



}
