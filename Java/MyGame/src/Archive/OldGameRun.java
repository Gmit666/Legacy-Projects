package Archive;

import game.characters.*;
import game.engine.GameWorld;
import game.map.GameMap;
import game.map.Position;

import java.util.Scanner;

public class OldGameRun {
    private static OldGameRun instance;
    public static final int DEFAULT_MAP_SIZE = 10;

    public static int MapSize(Scanner scanner) {
        int mapSize = 0;
        do {
            System.out.println("Enter the map size (minimum 10):");
            if (scanner.hasNextInt()) {
                mapSize = scanner.nextInt();
                scanner.nextLine(); // consume newline
                if (mapSize < 10) {
                    System.out.println("Size must be at least 10.");
                }
            } else {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // discard invalid token
                mapSize = 0;
            }
        } while (mapSize < 10);
        return mapSize;
    }

    public static String PlayerName(Scanner scanner)
    {
        String name = "";
        do {
            System.out.println("Enter your name:");
            name = scanner.next();
        }while (name.length() <= 0);
        return name;
    }
    public static PlayerCharacter CreatePlayer(Scanner scanner)
    {
        int ClassType = 0;
        PlayerCharacter player = null;
        String name = PlayerName(scanner);
        while(ClassType == 0)
        {
            OldMessage.ChooseCharacter();
            ClassType = scanner.nextInt();
            if(ClassType > 3 || ClassType < 0)
            {
                ClassType = 0;
                OldMessage.InvalidOption();
            }
        }
        switch (ClassType) {
            case 1:
                player = new Warrior(name);
                break;
            case 2:
                player = new Archer(name);
                break;
            case 3:
                player = new Mage(name);
                break;
            default:
                break;
        }
        return player;
    }
    public static OldGameRun getInstance(Scanner scanner)
    {
        if (instance == null) {
            instance = new OldGameRun(scanner);
        }
        return instance;
    }
    public static int GameInterface(Scanner scanner,PlayerCharacter player)
    {
        int option = 0, usepotion = 0;
        if(player instanceof Warrior warrior)
        {
            OldMessage.MapTravelWarrior();
            option = scanner.nextInt();
            switch (option) {
                case 1:
                    OldMessage.MoveOption();
                    return 1;
                case 2:
                    System.out.println(player.getInventory());
                    OldMessage.ChoosePotion();
                    usepotion = scanner.nextInt();
                    if(usepotion == 1)
                    {
                        player.usePotion();
                        break;
                    }
                    if (usepotion == 2) {
                        player.usePowerPotion();
                        break;
                    }
                    if(usepotion == 3)
                    {
                        return 0;
                    }
                    if(usepotion < 0 || usepotion >= 3)
                    {
                        OldMessage.InvalidOption();
                        return 0;
                    }
                    break;
                case 3:
                {
                    System.out.println(player);
                    return 0;
                }
            }
        }
        if(player instanceof Archer archer)
        {
            OldMessage.MapTravelArcher();
            option = scanner.nextInt();
            switch (option) {
                case 1:
                {
                    OldMessage.MoveOption();
                    return 1;
                }
                case 2:
                {
                    return 2;
                }

                case 3:
                {
                    System.out.println(player.getInventory());
                    OldMessage.ChoosePotion();
                    usepotion = scanner.nextInt();
                    if(usepotion == 1)
                    {
                        player.usePotion();
                        break;
                    }
                    if (usepotion == 2) {
                        player.usePowerPotion();
                        break;
                    }
                    if(usepotion == 3)
                    {
                        return 0;
                    }
                    if(usepotion < 0 || usepotion >= 3)
                    {
                        OldMessage.InvalidOption();
                        return 0;
                    }
                    break;
                }
                case 4:
                {
                    System.out.println(player);
                    return 0;
                }
            }
        }
        if(player instanceof Mage mage)
        {
            OldMessage.MapTravelWarrior();
            option = scanner.nextInt();
            switch (option) {
                case 1:
                    OldMessage.MoveOption();
                    return 1;
                case 2:
                    System.out.println(player.getInventory());
                    OldMessage.ChoosePotion();
                    usepotion = scanner.nextInt();
                    if(usepotion == 1)
                    {
                        player.usePotion();
                        return 0;
                    }
                    if (usepotion == 2) {
                        player.usePowerPotion();
                        return 0;
                    }
                    if(usepotion == 3)
                    {
                        return 0;
                    }
                    if(usepotion < 0 || usepotion >= 3)
                    {
                        OldMessage.InvalidOption();
                        return 0;
                    }
                    break;
                case 3:
                {
                    System.out.println(player);
                    return 0;
                }
            }
        }
        return 1;
    }
//    public static void GameStart(Scanner scanner)
//    {
//        PlayerCharacter player = GameWorld.getInstance().getPlayer();
//        GameMap map = GameMap.getInstance();
//        int visibleRange = 2,Move = 0;
//        int Option = 0;//0=Stay|1=move|2=RangedCombat
//        Position pos = new Position();
//        while (!player.isDead())
//        {
//            map.revealEntitiesAround(player.getPosition(), visibleRange);
//            map.printMap();
//            do{
//                Option = GameInterface(scanner,player);
//            }while (Option == 0);
//            if(Option == 1)
//            {
//                Message.MoveOption();
//                Move = scanner.nextInt();
//            }
//            else if(Option == 2)
//            {
//                Enemy enemy = CommonUtil.selectRangedTarget(scanner,player);
//                if(enemy != null)
//                {
//                    CombatSystem.resolveCombat(player,enemy,scanner);
//                    if(enemy.isDead())
//                    {
//                        pos = enemy.getPosition();
//                        Message.EnemyDefeated(enemy);
//                        player.updateTreasurePoint(enemy.defeat());
//                        map.clearEntitiesAt(pos);
//                        GameWorld.getInstance().removeEnemy(pos);
//                    }
//                }
//
//            }
//            pos = map.calculatePosition(Move, player.getPosition());
//            if (pos != null && pos.isInBounds() && map.canMoveTo(pos) ) {
//                if(map.isOccupied(pos) && map.getEntityAt(pos) instanceof Enemy enemyEntity)
//                {
//                    CombatSystem.resolveCombat(player,enemyEntity,scanner);
//                    if(enemyEntity.isDead())
//                    {
//                        Message.EnemyDefeated(enemyEntity);
//                        player.updateTreasurePoint(enemyEntity.defeat());
//                        map.clearEntitiesAt(pos);
//                        GameWorld.getInstance().removeEnemy(pos);
//                    }
//                }
//                else if(map.isOccupied(pos) && map.getEntityAt(pos) instanceof Potion potionEntity)
//                {
//                    Message.PickedPotion(potionEntity);
//                    player.addToInventory(potionEntity);
//                    map.clearEntitiesAt(pos);
//                    GameWorld.getInstance().removeItem(pos);
//                }
//                map.updateEntityPosition(player,pos);
//            }
//            if(GameWorld.getInstance().getEnemies().isEmpty())
//            {
//                Message.YouWon();
//                GameEnd(scanner);
//                break;
//            }
//
//        }
//    }

    public static void GameEnd(Scanner scanner)
    {
        PlayerCharacter player = GameWorld.getInstance().getPlayer();
        GameMap map = GameMap.getInstance();
        int visibleRange = 2;
        Position pos = new Position();
        map.revealEntitiesAround(player.getPosition(), visibleRange);
        map.printMap();
        OldMessage.DisplayCharacter(player);
    }
    public static void GameOver(Scanner scanner)
    {
        PlayerCharacter player = GameWorld.getInstance().getPlayer();
        GameMap map = GameMap.getInstance();
        int visibleRange = 2;
        Position pos = new Position();
    }

    private OldGameRun(Scanner scanner)
    {
        GameMap.Initialize(MapSize(scanner));
        PlayerCharacter player = CreatePlayer(scanner);
        GameWorld.getInstance().addPlayer(player);
        GameWorld.getInstance();
    }
}
