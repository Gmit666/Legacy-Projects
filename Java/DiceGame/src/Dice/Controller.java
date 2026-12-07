package Dice;

public class Controller {
    private DiceGui gui;
    private DiceLogic logic;
    private Player player;
    private AI ai;
    private boolean gameOver = false;
    private boolean Player1Turn = true;
    private boolean Player2Turn = false;

    public Controller(){
        player = new Player("Player");
        ai = new AI();
        gui = new DiceGui(this);
        logic = new DiceLogic();
    }
    public DiceLogic getLogic(){
        return logic;
    }
    public void startGame(){

    }
    public void endGame(){

    }
    public int getPlayerScore(){
        return player.getScore();
    }
    public int getAiScore(){
        return ai.getScore();
    }
    public String getPlayerName(){
        return player.getName();
    }
    public String getAiName(){
        return ai.getName();
    }
}
