package Dice;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DiceGui extends JFrame {
    private JPanel mainPanel;
    private JButton rollButton;
    private JButton confirmButton;
    private JButton addContinueButton;
    private JLabel scoreLabel;
    private JLabel scoreLabel2;
    private JLabel scoreLabel3;
    private JLabel scoreLabel4;
    private JLabel nameLabel;
    private DicePanel[] dicePanels = new DicePanel[6];
    private Controller controller;



    public DiceGui(Controller controller) {
        super("Dice Game");
        this.controller = controller;
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(Color.WHITE);
        MainPanel();
        setVisible(true);
    }

    public void MainPanel() {
        mainPanel = new JPanel(new BorderLayout());

        // ==== Stats Panel ====
        JPanel statsPanel = new JPanel(new GridLayout(2, 2));
        nameLabel = new JLabel("Player: " + controller.getPlayerName());
        scoreLabel = new JLabel("Score: " + controller.getPlayerScore());
        statsPanel.add(nameLabel);
        statsPanel.add(scoreLabel);
        statsPanel.add(new JLabel("Rolls: 0"));
        statsPanel.add(new JLabel("Wins: 0"));

        // ==== Dice Panel ====

        JPanel diceContainer = new JPanel(new GridBagLayout());
        diceContainer.setBackground(Color.WHITE);
        JPanel dicePanel = new JPanel(new GridLayout(3, 2, 0, 0)); // 20px spacing
        int random = 0;
        for (int i = 0; i < 6; i++) {
            dicePanels[i] = new DicePanel(random = new Random().nextInt(6) + 1);
            dicePanels[i].setBackground(Color.WHITE);
            dicePanels[i].setOnClickCallback(() -> {
                List<Integer> selectedValues = DicePanel.collectSelectedValues(dicePanels);
                System.out.println("Selected Dice: " + selectedValues);
                int score = controller.getLogic().CalculateScore(selectedValues);
                updateScore(score);
            });
            dicePanel.add(dicePanels[i]);
        }
        diceContainer.add(dicePanel);
        diceContainer.setBackground(Color.WHITE);

        // ==== Button Panel ====
        JPanel buttonPanel = new JPanel(new FlowLayout());
        rollButton = new JButton("Roll Dice");
        rollButton.addActionListener(e -> {
            controller.getLogic().rollDice();
            int[] newValues = controller.getLogic().getValues();

            for (int i = 0; i < 6; i++) {
                dicePanels[i].setValue(newValues[i]);
            }
        });

        buttonPanel.add(rollButton);
        confirmButton = new JButton("Confirm");
        confirmButton.addActionListener(e -> {
            if(!controller.getLogic().Bust())
            {

            }

                });
        buttonPanel.add(confirmButton);
        addContinueButton = new JButton("Add Continue");
        addContinueButton.addActionListener(e -> {

        });
        buttonPanel.add(addContinueButton);
        // ==== Layout Assembly ====
        mainPanel.add(statsPanel, BorderLayout.NORTH);
        mainPanel.add(diceContainer, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    public void updateScore(int score) {
        scoreLabel.setText("Score: " + score);
    }

    public void updateName(String name) {
        nameLabel.setText("Player: " + name);
    }





}
