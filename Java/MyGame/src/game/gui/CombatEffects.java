package game.gui;

import game.map.Position;

public class CombatEffects {
    private static CombatEffects instance;
    private MyGui view;

    private CombatEffects() {}

    public static CombatEffects getInstance() {
        if (instance == null) {
            synchronized (CombatEffects.class) {
                if (instance == null) {
                    instance = new CombatEffects();
                }
            }
        }
        return instance;
    }

    public void setView(MyGui view) {
        this.view = view;
    }

    public void showFloatingDamage(Position pos, int damage, boolean isCrit) {
        if (view != null) {
            view.showFloatingDamage(pos, damage, isCrit);
        }
    }
}
