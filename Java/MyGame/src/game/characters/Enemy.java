package game.characters;

import game.Driver.CommonUtil;

public abstract class Enemy extends AbstractCharacter{
    private int loot;
    public abstract Enemy copy();

    public Enemy()
    {
        super();
        int health = 0;
        while(health == 0)
        {
            health = CommonUtil.getRandomInt(50);
            setMaxHealth(health);
        }
        this.setHealth(health);
        this.loot = CommonUtil.getRandomInt(201) + 100;
    }
    public int defeat()
    {
        return loot;
    }
    public int getLoot()
    {
        return loot;
    }
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                super.toString() +
                ", loot=" + loot +
                "}";
    }

}
