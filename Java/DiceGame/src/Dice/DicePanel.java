package Dice;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DicePanel extends JPanel {
    private int value;
    private boolean selected = false;
    private List<Integer> selectedValues = new ArrayList<>();
    private Runnable onClickCallback;

    public void setOnClickCallback(Runnable callback) {
        this.onClickCallback = callback;
    }
    public DicePanel(int value) {
        this.value = value;
        setPreferredSize(new Dimension(100, 100));
        setBackground(Color.LIGHT_GRAY);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleSelected();
                if (onClickCallback != null) {
                    onClickCallback.run(); // notify DiceGui
                }
            }
        });

    }
    @Override
    public Insets getInsets() {
        return new Insets(15, 15, 15, 15); // top, left, bottom, right padding
    }

    private void toggleSelected() {
        selected = !selected;
        repaint();
    }

    public void setValue(int value) {
        this.value = value;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.WHITE);
        g.fillRect(10, 10, 60, 60);
        g.setColor(Color.BLACK);
        g.drawRect(10, 10, 60, 60); // Always draw the border

        if (selected) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(Color.RED);
            g2.setStroke(new BasicStroke(2));

            int margin = 5;
            int x = 10 - margin;
            int y = 10 - margin;
            int size = 60 + margin * 2;

            g2.drawOval(x, y, size, size);
        }


        g.setColor(Color.BLACK);
        drawPips(g, value);
    }


    private void drawPips(Graphics g, int value) {
        int leftX = 20;
        int centerX = 40;
        int rightX = 60;
        int topY = 20;
        int centerY = 40;
        int bottomY = 60;

        switch (value) {
            case 1:
                drawDot(g, centerX, centerY);
                break;
            case 2:
                drawDot(g, leftX, topY);
                drawDot(g, rightX, bottomY);
                break;
            case 3:
                drawDot(g, leftX, topY);
                drawDot(g, centerX, centerY);
                drawDot(g, rightX, bottomY);
                break;
            case 4:
                drawDot(g, leftX, topY);
                drawDot(g, rightX, topY);
                drawDot(g, leftX, bottomY);
                drawDot(g, rightX, bottomY);
                break;
            case 5:
                drawDot(g, leftX, topY);
                drawDot(g, rightX, topY);
                drawDot(g, centerX, centerY);
                drawDot(g, leftX, bottomY);
                drawDot(g, rightX, bottomY);
                break;
            case 6:
                drawDot(g, leftX, topY);
                drawDot(g, rightX, topY);
                drawDot(g, leftX, centerY);
                drawDot(g, rightX, centerY);
                drawDot(g, leftX, bottomY);
                drawDot(g, rightX, bottomY);
                break;
        }
    }

    private void drawDot(Graphics g, int x, int y) {
        int dotSize = 10;
        g.fillOval(x - dotSize / 2, y - dotSize / 2, dotSize, dotSize);
    }

    public boolean isSelected() {
        return selected;
    }
    public int getValue(){
        return value;
    }
    public static List<Integer> collectSelectedValues(DicePanel[] dicePanels) {
        List<Integer> selectedValues = new ArrayList<>();
        for (DicePanel die : dicePanels) {
            if (die.isSelected()) {
                selectedValues.add(die.getValue());
            }
        }
        return selectedValues;
    }

}

