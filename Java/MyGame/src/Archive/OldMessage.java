package Archive;

import game.characters.Enemy;
import game.characters.PlayerCharacter;
import game.combat.Combatant;
import game.combat.MagicAttacker;
import game.items.Potion;

import java.util.Scanner;

public class OldMessage {

    public static int ChooseOption(Scanner scanner, PlayerCharacter player){
        int Option = 0,num = 0;
        Object obj = player.getClass();
        if(obj instanceof MagicAttacker)
        {
            num +=1;
        }
        ChooseOptionInterface(num);
        Option = scanner.nextInt();
        return Option;
    }
    private static String getEntityLabel(Combatant c) {
        if (c instanceof PlayerCharacter pc) {
            return "Player " + pc.getName();
        } else if (c instanceof Enemy e) {
            return "Enemy " + e.getClass().getSimpleName();
        } else {
            return c.getClass().getSimpleName();
        }
    }

    public static void showAttackAttempt(Combatant attacker) {
        String who = getEntityLabel(attacker);
        System.out.println(who + " is trying to attack!");
    }

    public static void showAttackHit(Combatant attacker, int damage) {
        String who = getEntityLabel(attacker);
        System.out.println(who + " hit for " + damage + " damage!");
    }

    public static void showAttackMiss(Combatant attacker) {
        String who = getEntityLabel(attacker);
        System.out.println(who + " missed the attack!");
    }


    public static void PickedPotion(Potion potion)
    {
        System.out.println("You picked up a "+potion.getClass().getSimpleName() +"!");
    }
    public static void EnemyDefeated(Enemy enemy)
    {
        System.out.println("You defeated the "+enemy.getClass().getSimpleName()+"!");
    }
    public static void YouWon()
    {
        System.out.println("You won!");
    }
    public static void MapTravelWarrior()
    {
        System.out.println("Choose option:\n" +
                "1. Move\n" +
                "2. Open inventory\n" +
                "3. Display stats");

    }
    public static void MapTravelArcher()
    {
        System.out.println("Choose option:\n" +
                "1. Move\n" +
                "2. Attack from range\n" +
                "3. Open inventory\n" +
                "4. Display stats");

    }
    public static void MapTravelMage()
    {
        System.out.println("Choose option:\n" +
                "1. Move\n" +
                "2. Cast spell from range\n" +
                "3. Open inventory\n" +
                "4. Display stats");

    }
    public static void MoveOption()
    {
        System.out.println("Choose where to move:\n" +
                "1. Up\n" +
                "2. Down\n" +
                "3. Left\n" +
                "4. Right");

    }
    public static void ChooseCharacter()
    {
        System.out.println("Enter your character choice:" +
                "\n1. Warrior" +
                "\n2. Archer" +
                "\n3. Mage");

    }
    public static void InvalidOption()
    {
        System.out.println("Invalid option.");
    }
    public static void DisplayCharacter(PlayerCharacter player)
    {

    }
    public static void InvalidMoveMessage()
    {
        System.out.println("Invalid move. Try again.");
    }
    public static void DisplayMessage(int message)
    {
        switch (message) {
            case 0:
                System.out.println("You are out of range.");
                break;
            case 1:
                System.out.println("You don't have enough power.");
                break;
            case 2:
                System.out.println("You don't have enough health.");
                break;
            case 3:
                System.out.println("You don't have enough mana.");
                break;

        }
    }
    public static void ErrorMessages(int num)
    {

    }

    public static void ChooseOptionInterface(int num)
    {
        switch (num) {
            case 1:
                System.out.println("Choose an option:\n" +
                        "1. Attack\n" +
                        "2. Open Inventory");
                break;
            case 2:
                System.out.println("Choose an option:\n" +
                        "1. Attack\n" +
                        "2. Open Inventory\n" +
                        "3. Switch Element");
                break;

            default:
                InvalidOption();
        }

    }
    public static void ChooseElement()
    {
        System.out.println("Choose your element:" +
                "\n1. Fire" +
                "\n2. Icd" +
                "\n3. Lightning" +
                "\n4. Acid");
    }
    public static void ChoosePotion()
    {
        System.out.println("Choose a potion:\n" +
                "1. Health potion\n" +
                "2. Power potion\n" +
                "3. Cancel");
    }
    public static void SameElement()
    {
        System.out.println("Cannot switch to same Element!");
    }
    public static void BattleStatus(Combatant A, Combatant B) {
        printStatus(A);
        printStatus(B);
    }

    private static void printStatus(Combatant c) {
        if (c instanceof PlayerCharacter pc) {
            // prints player’s name, subclass (e.g. “Warrior”), and current HP
            System.out.printf(
                    "Player: %s – Class: %s – HP: %d%n",
                    pc.getName(),
                    pc.getClass().getSimpleName(),
                    pc.getHealth()
            );
        }
        else if (c instanceof Enemy e) {
            // prints the enemy type (its subclass name) and HP
            System.out.printf(
                    "Enemy: %s – HP: %d%n",
                    e.getClass().getSimpleName(),
                    e.getHealth()
            );
        }
        else {
            // fallback for other Combatants
            System.out.printf(
                    "Entity: %s – HP: %d%n",
                    c.getClass().getSimpleName(),
                    c.getHealth()
            );
        }
    }
    public static void CriticalHit()
    {
        System.out.println("Critical hit!");
    }
    public static void GoblinThrow()
    {
        System.out.println("Goblin throws a stone!");
    }
    public static void OrcThrow()
    {
        System.out.println("Orc throws a boulder!");
    }
    public static void UnOptimalRange()
    {
        System.out.println("Unoptimal range. Damage is halved!");
    }

    public static void WrongMapSize()
    {
        System.out.println("Wrong map size. Map size must be greater than 10!");
    }

}
