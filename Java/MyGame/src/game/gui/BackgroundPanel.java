package game.gui;

import game.Driver.CommonUtil;

import javax.swing.*;
import java.awt.*;

public class BackgroundPanel extends JPanel {
    private Image backgroundImage;

    public BackgroundPanel(String imagePath) {
        try {
            backgroundImage = new ImageIcon(getClass().getResource(imagePath)).getImage();
        } catch (Exception e) {
            System.err.println("Could not load background: " + imagePath);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    public static String RandomMap()
    {
        int random = CommonUtil.getRandomInt(4);
        switch (random)
        {
            case 0:
            {
                return ("/maps/Ver1Day.jpg");
            }
            case 1:
            {
                return ("/maps/Ver2Day.jpg");
            }
            case 2:
            {
                return ("/maps/Ver1Night.jpg");
            }
            case 3:
            {
                return ("/maps/Ver2Night.jpg");
            }
        }
        return ("/maps/Ver1Day.jpg");
    }
}

