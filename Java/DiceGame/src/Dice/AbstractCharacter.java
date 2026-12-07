package Dice;

public class AbstractCharacter {
    private int Score;
    private String Name;
    private Die[] dice;

    public AbstractCharacter(String name){
        Score = 0;
        Name = name;
    }
    public int getScore(){
        return Score;
    }
    public String getName(){
        return Name;
    }
}
