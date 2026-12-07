package game.core;

import game.items.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Inventory {
    private List<GameItem> item;

    public Inventory()
    {

        item = new ArrayList<>();
    }
    public boolean addItem(GameItem item)
    {
        return this.item.add(item);
    }
    public boolean RemoveItem(GameItem item)
    {
        return this.item.remove(item);
    }
    public List<GameItem> getItems()
    {
        return item;
    }
    public boolean isEmpty()
    {
        return item.isEmpty();
    }
    public int size()
    {

        return item.size();
    }

    public boolean itemExist(GameItem other) {
        for (int i = 0; i < item.size(); i++) {
            if (item.get(i).getClass() == other.getClass()) {
                return true;
            }
        }
        return false;
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Inventory:\n");
        // loop over your list of items (assumed field name `items`)
        for (GameItem gi : item) {
            sb.append(gi.getDisplaySymbol())
                    .append(System.lineSeparator());
        }
        return sb.toString();
    }

    public Object get(int i) {
        return item.get(i);
    }
}
