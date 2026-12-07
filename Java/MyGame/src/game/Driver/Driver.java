package game.Driver;
//Author: <Amit Garala 207946286>

import game.engine.Controller;
import game.engine.GameWorld;
import game.gui.*;
import java.util.Scanner;

public class Driver {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GameWorld model = GameWorld.getInstance();
        MyGui view = new MyGui(scanner);
        Controller controller = new Controller(model, view);
        view.setVisible(true);

        scanner.close();
    }
}
