package game.gui;

import game.builder.PlayerBuilder;
import game.characters.*;
import game.combat.Combatant;
import game.combat.MagicAttacker;
import game.combat.MagicElement;
import game.core.GameEntity;
import game.decorators.PlayerCharacterDecorator;
import game.engine.Controller;
import game.engine.GameWorld;
import game.items.Interactable;
import game.items.Potion;
import game.items.Treasure;
import game.map.GameMap;
import game.map.Position;
import game.combat.CombatSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;

public class MyGui extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private Controller controller;
    private SpriteManager spriteManager;
    private JTextField sizeField;
    private JTextField NameField;
    private JToggleButton warriorBtn;
    private JToggleButton archerBtn;
    private JToggleButton mageBtn;
    private JLabel[][] tileGrid;
    private JLabel Health;
    private JLabel Power;
    private JLabel Treasure;
    private JLabel Class;
    private JLabel Name;
    private JLabel BaseStat;
    private Position selectedTilePos;
    private PlayerClass selectedPlayerClass;
    private int EnemiesSlayed = 0;
    private int PotionsUsed = 0;
    private JPanel[][] cellGrid;
    private String keyPressed = "";
    private JPopupMenu activePopupMenu = null;
    private JLabel Time;
    private JLabel timeLabel;
    private int currentMapSize;
    private JPanel currentMapPanel;
    private String currentMapBackground;
    private final String MAP_CARD = "Map";
    private final int Size = 450;

    public MyGui(Scanner scanner) {
        super("MyGame");

        // --- add File menu for Save/Load ---
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem saveItem = new JMenuItem("Save Game");
        saveItem.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Game");
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                try {
                    controller.saveToFile(f.getAbsolutePath());
                    JOptionPane.showMessageDialog(this, "Game saved to:\n" + f.getAbsolutePath());
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Failed to save:\n" + ex.getMessage(),
                            "Save Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JMenuItem loadItem = new JMenuItem("Load Game");
        loadItem.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Load Game");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                try {
                    controller.loadFromFile(f.getAbsolutePath());
                    // refresh UI after load
                    UpdateMap();
                    UpdateStats(controller.getPlayer());
                    SwitchToPanel("Map");
                    JOptionPane.showMessageDialog(this, "Game loaded from:\n" + f.getAbsolutePath());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Failed to load:\n" + ex.getMessage(),
                            "Load Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);


        cardLayout = new CardLayout();
        mainPanel   = new JPanel(cardLayout);
        spriteManager = new SpriteManager();

        AddGamePanel(MainMenuPanel(), "MainMenu");
        AddGamePanel(InitializePanel(scanner), "Initialize");

        setContentPane(mainPanel);

        setSize(Size, Size);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }


    private JPanel MainMenuPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.PAGE_AXIS));
        add(panel);

        Dimension PbuttonSize = new Dimension(200, 100);
        Dimension MaxButtonSize = new Dimension(200, 70);
        Dimension MinButtonSize = new Dimension(200, 50);

        JButton playButton = new JButton("Start Game");
        playButton.setMaximumSize(MaxButtonSize);
        playButton.setPreferredSize(PbuttonSize);
        playButton.setMinimumSize(MinButtonSize);
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playButton.addActionListener(e -> SwitchToPanel("Initialize"));
        JButton exitButton = new JButton("Exit");
        exitButton.setMaximumSize(MaxButtonSize);
        exitButton.setPreferredSize(PbuttonSize);
        exitButton.setMinimumSize(MinButtonSize);
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.addActionListener(e -> System.exit(0));

        panel.add(Box.createVerticalGlue());
        panel.add(playButton);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(exitButton);
        panel.add(Box.createVerticalGlue());
        return panel;
    }
    private JPanel InitializePanel(Scanner scanner)
    {
        JPanel panel = new JPanel();
        Dimension TextAreaSize = new Dimension(100, 30);
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JLabel size = new JLabel("Map Size: ");
        sizeField = new JTextField();
        sizeField.setPreferredSize(new Dimension(TextAreaSize.width, TextAreaSize.height));
        row1.add(size);
        row1.add(sizeField);
        panel.add(row1);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JLabel PlayerName = new JLabel("Nickname: ");
        NameField = new JTextField();
        NameField.setPreferredSize(new Dimension(TextAreaSize.width, TextAreaSize.height));
        row2.add(PlayerName);
        row2.add(NameField);
        panel.add(row2);

        warriorBtn = new JToggleButton("Warrior");
        archerBtn = new JToggleButton("Archer");
        mageBtn = new JToggleButton("Mage");

        warriorBtn.addActionListener(e -> selectedPlayerClass = PlayerClass.WARRIOR);
        archerBtn.addActionListener(e -> selectedPlayerClass = PlayerClass.ARCHER);
        mageBtn.addActionListener(e -> selectedPlayerClass = PlayerClass.MAGE);

        ButtonGroup classGroup = new ButtonGroup();
        classGroup.add(warriorBtn);
        classGroup.add(archerBtn);
        classGroup.add(mageBtn);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        row3.add(warriorBtn);
        row3.add(archerBtn);
        row3.add(mageBtn);
        panel.add(row3);


        JCheckBox boostAtk = new JCheckBox("Attack +2");
        JCheckBox shield    = new JCheckBox("Shield 20%");
        JCheckBox range     = new JCheckBox("Range +1");
        JPanel decoRow = new JPanel(new FlowLayout());
        decoRow.add(new JLabel("Perks (max 2):"));
        decoRow.add(boostAtk);
        decoRow.add(shield);
        decoRow.add(range);
        panel.add(decoRow);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> SwitchToPanel("MainMenu"));
        JButton nextBtn = new JButton("Start Game");
        nextBtn.addActionListener(e -> {
            int mapSize = 0;
            String name = null;
            String classType = null;
            boolean validInput = true;
            mapSize = Integer.parseInt(sizeField.getText());
            name = NameField.getText();
            classType = getSelectedClass();

            if ( !controller.CheckMapSize(mapSize) )
            {
                JOptionPane.showMessageDialog(this, "Map Size must be between 10 and 50");
                sizeField.setText("");
                validInput = false;
            }
            if ( !controller.CheckPlayerName(name) )
            {
                JOptionPane.showMessageDialog(this, "Player Name cannot be empty");
                NameField.setText("");
                validInput = false;
            }
            if ( classType == null ){
                JOptionPane.showMessageDialog(this, "Please select a class");
                validInput = false;
            }
            if (validInput) {
                // enforce at most two perks
                int perkCount = 0;
                if (boostAtk.isSelected()) perkCount++;
                if (shield.isSelected())    perkCount++;
                if (range.isSelected())     perkCount++;
                if (perkCount > 2) {
                    JOptionPane.showMessageDialog(this, "Please choose at most two perks.");
                    return;
                }

                // build the player with any selected decorators
                PlayerBuilder pb = new PlayerBuilder(classType, name);
                if (boostAtk.isSelected()) pb.withAttackBoost(2);
                if (shield   .isSelected()) pb.withShield(0.2f);
                if (range    .isSelected()) pb.withRangeBoost(1);
                PlayerCharacter built = pb.build();

                // hand the built player over to the controller
                controller.setPlayer(built);

                // now initialize the map and start the game
                String map = "Map";
                controller.SetMapSize(mapSize);
                JPanel mapPanel = MapPanel(mapSize);
                AddGamePanel(mapPanel, map);
                controller.GameStart();
            }


        });
        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        row4.add(backBtn);
        row4.add(nextBtn);
        panel.add(row4);

        return panel;
    }
    private String getSelectedClass() {
        if (warriorBtn.isSelected()) return "Warrior";
        if (archerBtn.isSelected()) return "Archer";
        if (mageBtn.isSelected()) return "Mage";
        return null;
    }
    public void ResizeFrame(int mapSize)
    {
        setSize(mapSize * 50, mapSize * 30);
        setLocationRelativeTo(null);
    }

    public JPanel MapPanel(int mapSize) {
        ResizeFrame(20);
        this.currentMapSize = mapSize;
        JPanel container = new JPanel(new BorderLayout());
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        if (currentMapBackground == null) {
            currentMapBackground = BackgroundPanel.RandomMap();
        }
        BackgroundPanel mapPanel = new BackgroundPanel(currentMapBackground);
        mapPanel.setLayout(new GridLayout(mapSize, mapSize, 1, 1));
        mapPanel.setPreferredSize(new Dimension(30 * mapSize, 30 * mapSize));
        GameMap map = GameMap.getInstance();
        this.tileGrid = new JLabel[mapSize][mapSize];
        this.cellGrid = new JPanel[mapSize][mapSize];
        for (int row = 0; row < mapSize; row++) {
            for (int col = 0; col < mapSize; col++) {
                Position pos = new Position(row, col);

                JLabel tile = new JLabel();
                tile.setOpaque(false);
                tile.setHorizontalAlignment(SwingConstants.CENTER);
                tile.setVerticalAlignment(SwingConstants.CENTER);
                tile.setAlignmentX(0.5f);
                tile.setAlignmentY(0.5f);

                JLabel redGlow = new JLabel();
                redGlow.setOpaque(true);
                redGlow.setBackground(new Color(255, 0, 0, 80));
                redGlow.setVisible(false);
                redGlow.setAlignmentX(0.5f);
                redGlow.setAlignmentY(0.5f);
                redGlow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

                JLabel greenGlow = new JLabel();
                greenGlow.setOpaque(true);
                greenGlow.setBackground(new Color(0, 255, 0, 80));
                greenGlow.setVisible(false);
                greenGlow.setAlignmentX(0.5f);
                greenGlow.setAlignmentY(0.5f);
                greenGlow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

                JPanel cell = new JPanel();
                cell.setLayout(new OverlayLayout(cell));
                cell.setAlignmentX(Component.CENTER_ALIGNMENT);
                cell.setAlignmentY(Component.TOP_ALIGNMENT);
                cell.setOpaque(false);
                cell.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                cell.putClientProperty("redHighlight", redGlow);
                cell.putClientProperty("greenHighlight", greenGlow);

                JProgressBar hpBar = new JProgressBar(0, 100);
                hpBar.setValue(100);
                hpBar.setMinimumSize(new Dimension(30, 6));
                hpBar.setMaximumSize(new Dimension(30, 6));
                hpBar.setPreferredSize(new Dimension(30, 6));
                hpBar.setForeground(Color.RED);
                hpBar.setBackground(Color.DARK_GRAY);
                hpBar.setBorderPainted(false);
                hpBar.setVisible(false);
                hpBar.setAlignmentX(Component.CENTER_ALIGNMENT);

                Box verticalBox = Box.createVerticalBox();
                verticalBox.setOpaque(false);
                verticalBox.add(hpBar);
                verticalBox.add(Box.createVerticalStrut(2));
                verticalBox.add(tile);
                verticalBox.setAlignmentX(0.5f);

                cell.putClientProperty("healthBar", hpBar);

                cell.add(redGlow);
                cell.add(greenGlow);
                cell.add(verticalBox);

                tileGrid[row][col] = tile;
                cellGrid[row][col] = cell;
                mapPanel.add(cell);

                final int finalRow = row;
                final int finalCol = col;
                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        highlightSelectedCell(finalRow, finalCol);
                        selectedTilePos = new Position(finalRow, finalCol);
                        if (SwingUtilities.isRightMouseButton(e)) {
                            GameEntity clickedEntity = map.getEntityAt(selectedTilePos);
                            showCombatantStats(clickedEntity, cell, e.getX(), e.getY());
                            SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
                            return;
                        }
                        if (!map.isOccupied(pos)) {
                            PlayerMove(tile);
                        } else if (controller.getPlayer().getPosition().distanceTo(pos) == 1 && !(map.getEntityAt(pos) instanceof Combatant)) {
                            flashGreen(pos);
                            OtherEntity(finalRow, finalCol);
                        }
                    }
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        cell.setBorder(BorderFactory.createLineBorder(Color.YELLOW));
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        cell.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                    }
                });
            }
        }


        container.add(mapPanel, BorderLayout.CENTER);

        // === Event Log Panel (Right / EAST) ===
        // === Battle Log Panel with Title ===
        JPanel logPanel = new JPanel();
        logPanel.setLayout(new BorderLayout());
        logPanel.setPreferredSize(new Dimension(200, 0));

        JLabel logTitle = new JLabel("Battle Log", SwingConstants.CENTER);
        logTitle.setFont(new Font("Arial", Font.BOLD, 16));
        logTitle.setOpaque(true);
        logTitle.setBackground(Color.DARK_GRAY);
        logTitle.setForeground(Color.WHITE);
        logTitle.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JTextArea eventLog = new JTextArea();
        Messages.setLogArea(eventLog);
        eventLog.setBackground(Color.LIGHT_GRAY);
        eventLog.setEditable(false);
        eventLog.setLineWrap(true);
        eventLog.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(eventLog);

        // Add title + log area to the log panel
        logPanel.add(logTitle, BorderLayout.NORTH);
        logPanel.add(scrollPane, BorderLayout.CENTER);

        // Add the log panel to the container
        container.add(logPanel, BorderLayout.EAST);


        // === Bottom Control Panel (SOUTH) ===
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Left: Player stats
        JPanel PlayerInfo = new JPanel(new GridLayout(3, 2, 10, 5));
        Health = new JLabel("Health: " + controller.getPlayer().getHealth());
        Power = new JLabel("Power: " + controller.getPlayer().getPower());
        Treasure = new JLabel("Treasure: " + controller.getPlayer().getTreasurePoints() );
        PlayerCharacter displayed = controller.getPlayer();       // shows decorated stats
        PlayerCharacter raw       = getRawPlayer();               // for subclass casts

        Name  = new JLabel("Name: "  + displayed.getName());
        Class = new JLabel("Class: " + raw.getClass().getSimpleName());

        if (selectedPlayerClass == PlayerClass.MAGE) {
            BaseStat = new JLabel("Element: " + ((Mage) raw).getElement());
        }
        else if (selectedPlayerClass == PlayerClass.ARCHER) {
            double value = ((Archer) raw).getAccuracy();
            BaseStat = new JLabel("Accuracy: " + String.format("%.3f", value));
        }
        else { // WARRIOR
            BaseStat = new JLabel("Defence: " + ((Warrior) raw).getDefence());
        }

        PlayerInfo.add(Name);
        PlayerInfo.add(Health);

        PlayerInfo.add(Class);
        PlayerInfo.add(Power);

        PlayerInfo.add(Treasure);
        PlayerInfo.add(BaseStat);

        bottomPanel.add(PlayerInfo, BorderLayout.WEST);

        timeLabel = new JLabel("Time: 00:00");
        timeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        timeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);



        // Right: Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton inventoryBtn = new JButton("Inventory");
        inventoryBtn.addActionListener(e -> {
            OpenInventory(controller.getPlayer(),mapPanel);
        });

        JButton attackBtn = new JButton("Attack");
        attackBtn.addActionListener(e -> {
            HandleAttack(controller.getPlayer(),mapPanel,map);
        });


        if(selectedPlayerClass == PlayerClass.MAGE)
        {
            JButton SwitchElement = new JButton("Switch Element");
            SwitchElement.addActionListener(e -> {
                handleSwitchElement(controller.getPlayer(),mapPanel,SwitchElement);
            });

            SwitchElement.setVisible(true);
            actionPanel.add(SwitchElement);
        }




        actionPanel.add(inventoryBtn);
        actionPanel.add(attackBtn);

        JButton undoBtn = new JButton("Undo");
        undoBtn.addActionListener(e -> controller.undoLastAction());
        actionPanel.add(undoBtn);

        bottomPanel.add(actionPanel, BorderLayout.EAST);
        container.add(bottomPanel, BorderLayout.SOUTH);

        mapPanel.setFocusable(true);
        mapPanel.requestFocusInWindow();

        mapPanel.setFocusable(true);
        mapPanel.requestFocusInWindow();

        InputMap inputMap = mapPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = mapPanel.getActionMap();

        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        timePanel.add(timeLabel);
        bottomPanel.add(timePanel, BorderLayout.CENTER);
        // Helper method to bind keys to actions
        Runnable arrowKeyAction = () -> {
            // 1) If we thought we were in combat but that enemy is now gone, reset combat
            Combatant ce = controller.getCurrentEnemy();
            if (controller.getisInCombat() && (ce == null || ce.isDead())) {
                controller.setInCombat(false);
                controller.setCurrentEnemy(null);
            }

            // 2) If still in combat, just redraw & bail out
            if (controller.getisInCombat()) {
                UpdateMap();
                UpdateStats(controller.getPlayer());
                SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
                return;
            }

            // 3) Close any lingering stats popup
            if (activeStatsPopup != null && activeStatsPopup.isVisible()) {
                activeStatsPopup.setVisible(false);
                activeStatsPopup = null;
            }

            // 4) Normal movement logic
            Position current = controller.getPlayer().getPosition();
            int newRow = current.getRow(), newCol = current.getCol();
            switch (keyPressed) {
                case "UP"    -> newRow--;
                case "DOWN"  -> newRow++;
                case "LEFT"  -> newCol--;
                case "RIGHT" -> newCol++;
            }

            if (newRow < 0 || newCol < 0 || newRow >= tileGrid.length || newCol >= tileGrid[0].length)
                return;

            Position target = new Position(newRow, newCol);
            if (!map.isOccupied(target)) {
                PlayerMove(tileGrid[newRow][newCol]);
            } else if (map.getEntityAt(target) != null
                    && controller.getPlayer().getPosition().distanceTo(target) == 1
                    && !(map.getEntityAt(target) instanceof Combatant)) {
                flashGreen(target);
                OtherEntity(newRow, newCol);
            }
        };


        String[] directions = {"UP", "DOWN", "LEFT", "RIGHT"};
        int[] keys = {KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT};

        for (int i = 0; i < directions.length; i++) {
            String dir = directions[i];
            int key = keys[i];

            inputMap.put(KeyStroke.getKeyStroke(key, 0), dir);
            actionMap.put(dir, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    keyPressed = dir;
                    arrowKeyAction.run();
                }
            });
        }


        SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
        this.currentMapPanel = container;
        return container;
    }

    public JPanel EndGamePanel() {

        // Safely get the player (controller may not have it)
        PlayerCharacter player = controller.getPlayer();
        if (player == null) {
            player = GameWorld.getInstance().getPlayer();
        }
        int finalScore = (player != null) ? player.getTreasurePoints() : 0;

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.PAGE_AXIS));
        panel.add(Box.createVerticalGlue());

        JLabel GameOverLabel = new JLabel("Game Over!");
        GameOverLabel.setHorizontalAlignment(SwingConstants.CENTER);
        GameOverLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        GameOverLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel scoreLabel    = new JLabel("Score: " + finalScore);
        JLabel EnemiesSlayedLabel = new JLabel("Enemies Slayed: " + EnemiesSlayed);

        int elapsedSeconds = controller.getElapsedTime();
        int minutes        = elapsedSeconds / 60;
        int seconds        = elapsedSeconds % 60;
        String timeFormatted = String.format("Time: %02d:%02d", minutes, seconds);
        JLabel timeLabel   = new JLabel(timeFormatted);

        JLabel StatsLabel  = new JLabel("Potions used: " + PotionsUsed);

        for (JLabel lbl : new JLabel[]{StatsLabel, scoreLabel, EnemiesSlayedLabel, timeLabel}) {
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        panel.add(GameOverLabel);
        panel.add(scoreLabel);
        panel.add(EnemiesSlayedLabel);
        panel.add(timeLabel);
        panel.add(StatsLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(Box.createVerticalGlue());

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton MainMenu = new JButton("Main Menu");
        MainMenu.addActionListener(e -> {
            controller.ResetGame();        // clear game state
            ResizeMainMenu();             // resize back to menu size
            controller.SwitchScreen("MainMenu"); // show the main menu
        });


        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));

        row.add(MainMenu);
        row.add(exitButton);
        panel.add(row);

        return panel;
    }

    public void AddGamePanel(JPanel panel,String name) {

        mainPanel.add(panel, name);
    }
    public void SwitchToPanel(String name) {
        cardLayout.show(mainPanel, name);
        setVisible(true);
    }

    public void setController(Controller controller) {
        this.controller = controller;
    }

    public CardLayout getCardLayout() {
        return cardLayout;
    }

    public SpriteManager getSpriteManager() {
        return spriteManager;
    }

    private ImageIcon getIconForSymbol(String symbol) {
        return switch (symbol) {
            case "Wr" -> spriteManager.Warrior;
            case "Ar" -> spriteManager.Archer;
            case "Mg" -> spriteManager.Mage;
            case "G" -> spriteManager.Goblin;
            case "O" -> spriteManager.Orc;
            case "D" -> spriteManager.Dragon;
            case "Tr" -> spriteManager.Treasure;
            case "Hp" -> spriteManager.Health_Potion;
            case "Pp" -> spriteManager.Power_Potion;
            case "W" -> spriteManager.Wall;
            default   -> null;
        };
    }

    public void UpdateMap() {
        GameMap map = GameMap.getInstance();
        int mapSize = map.getMapSize();

        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j < mapSize; j++) {
                Position pos = new Position(i, j);
                JPanel cell = cellGrid[i][j];
                JLabel tile = tileGrid[i][j];

                // 1) Clear previous icon/text
                tile.setIcon(null);
                tile.setText("");

                // 2) Hide the health bar by default
                JProgressBar hpBar = (JProgressBar) cell.getClientProperty("healthBar");
                if (hpBar != null) {
                    hpBar.setVisible(false);
                }

                // 3) Skip everything if this tile was never revealed
                if (!map.isRevealed(pos)) {
                    cell.revalidate();
                    cell.repaint();
                    continue;
                }

                // 4) Draw whatever entity is here (if any)
                GameEntity entity = map.getEntityAt(pos);
                if (entity != null) {
                    String symbol = entity.getDisplaySymbol();
                    ImageIcon icon = getIconForSymbol(symbol);
                    tile.setHorizontalAlignment(SwingConstants.CENTER);
                    tile.setVerticalAlignment(SwingConstants.CENTER);

                    if (icon != null) {
                        tile.setIcon(icon);
                    } else {
                        tile.setText(symbol);
                    }

                    // 5) Show HP bar for combatants
                    if (entity instanceof Combatant c && hpBar != null) {
                        int max     = c.getMaxHealth();
                        int current = c.getHealth();
                        hpBar.setMaximum(max);
                        hpBar.setValue(current);

                        float ratio = (float)current / max;
                        if (ratio > 0.7f)       hpBar.setForeground(Color.GREEN);
                        else if (ratio > 0.3f)  hpBar.setForeground(Color.ORANGE);
                        else                     hpBar.setForeground(Color.RED);

                        hpBar.setVisible(true);
                        hpBar.revalidate();
                        hpBar.repaint();
                    }
                }

                // 6) Refresh the cell
                cell.revalidate();
                cell.repaint();
            }
        }
    }


    private ImageIcon scaleIcon(ImageIcon icon, int width, int height) {
        Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    public void UpdateStats(PlayerCharacter player) {
        PlayerCharacter raw = getRawPlayer();
        Health.setText("Health: " + player.getHealth());
        Power.setText("Power: " + player.getPower());
        Treasure.setText("Treasure: " + player.getTreasurePoints());
        Name.setText("Name: " + player.getName());
        Class.setText("Class: " + raw.getClass().getSimpleName());

        if (selectedPlayerClass == PlayerClass.MAGE) {
            BaseStat.setText("Element: " + ((Mage) raw).getElement());
        }
        else if (selectedPlayerClass == PlayerClass.ARCHER) {
            double value = ((Archer) raw).getAccuracy();
            BaseStat.setText("Accuracy: " + String.format("%.3f", value));
        }
        else { // WARRIOR
            BaseStat.setText("Defence: " + ((Warrior) raw).getDefence());
        }
    }


    public void UpdateEnemiesSlayed(int enemiesSlayed) {
        JLabel enemiesSlayedLabel = new JLabel("Enemies Slayed: " + enemiesSlayed);
    }

    public void UpdateInventory(String inventory) {
        JLabel inventoryLabel = new JLabel("Inventory: " + inventory);
        inventoryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        inventoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        inventoryLabel.setFont(new Font("Arial", Font.BOLD, 15));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        row.add(inventoryLabel);
        JPanel panel = (JPanel) mainPanel.getComponent(0);
        panel.add(row, "InventoryPanel");
        panel.revalidate();
    }
    public void PlayerMove(JLabel source) {
        controller.saveState();

        // 1) If we thought we were in combat but the enemy is gone/dead → clear combat
        if (controller.getisInCombat()) {
            Combatant ce = controller.getCurrentEnemy();
            if (ce == null || ce.isDead()) {
                synchronized (controller.getCombatLock()) {
                    controller.setInCombat(false);
                    controller.setCurrentEnemy(null);
                    controller.getCombatLock().notifyAll();
                }
                // also clear any glow if needed:
                // setGlow(controller.getPlayer().getPosition(), false, false);
            }
        }

        // 2) If still in combat, block movement
        if (controller.getisInCombat()) {
            Messages.CantMoveDuringCombat();
            return;
        }

        // 3) Normal one‐tile move
        PlayerCharacter player = controller.getPlayer();
        GameMap map = GameMap.getInstance();

        outer:
        for (int i = 0; i < tileGrid.length; i++) {
            for (int j = 0; j < tileGrid[i].length; j++) {
                if (tileGrid[i][j] == source) {
                    Position pos = new Position(i, j);
                    if (player.getPosition().distanceTo(pos) == 1) {
                        // remove from old cell
                        map.clearEntitiesAt(player.getPosition());
                        // update position
                        player.getPosition().updatePosition(i, j);
                        map.updateEntityPosition(player, player.getPosition());
                        // reveal around
                        map.revealEntitiesAround(player.getPosition(),
                                controller.getVisibleRange());
                        UpdateMap();
                    }
                    break outer;
                }
            }
        }
    }



    public void OtherEntity(int row,int col ){
        PlayerCharacter player = controller.getPlayer();
        GameMap map = GameMap.getInstance();
        Position pos = new Position(row,col);
        GameEntity entity = map.getEntityAt(pos);
        if(entity instanceof Combatant enemy)
        {
            //CombatSystem.resolveCombat(player,enemy,source);
        }
        else if(entity instanceof Interactable item)
        {
            if(item instanceof Treasure)
            {
                if(!item.interact(player))
                {
                    map.clearEntitiesAt(pos);
                }
                UpdateMap();
                UpdateStats(player);
            }

            else{
                item.interact(player);
                map.clearEntitiesAt(pos);
                UpdateMap();
            }

        }
    }
    private void highlightSelectedTile(int row, int col) {
        for (int i = 0; i < tileGrid.length; i++) {
            for (int j = 0; j < tileGrid[0].length; j++) {
                tileGrid[i][j].setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            }
        }
        tileGrid[row][col].setBorder(BorderFactory.createLineBorder(Color.RED, 2));
    }
    private void highlightSelectedCell(int row, int col) {
        // 1) reset every cell’s border to default
        for (int r = 0; r < cellGrid.length; r++) {
            for (int c = 0; c < cellGrid[r].length; c++) {
                cellGrid[r][c]
                        .setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            }
        }

        // 2) if the click was inside bounds, paint *just* that border red
        if (row >= 0 && row < cellGrid.length
                && col >= 0 && col < cellGrid[row].length) {
            cellGrid[row][col]
                    .setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        }
    }

    public JPanel[][] getCellGrid() {
        return cellGrid;
    }

    public enum PlayerClass{
        WARRIOR,
        ARCHER,
        MAGE;
    }
    private int getAttackRange() {
        return switch (selectedPlayerClass) {
            case WARRIOR -> 1;
            case ARCHER, MAGE -> 2;
        };
    }
    private JPopupMenu activeStatsPopup = null; // Add this to your class fields

    private void showCombatantStats(GameEntity entity, Component invoker, int x, int y) {
        // 1) unwrap any CombatantDecorator layers
        GameEntity realEntity = entity;
        if (entity instanceof game.decorators.CombatantDecorator cd) {
            realEntity = (GameEntity) cd.getDecoratedCombatant();
        }

        // 2) build the message based on the unwrapped entity
        String message;
        if (realEntity instanceof PlayerCharacter pc) {
            message = String.format(
                    "<html><b><font size='+1'>Player</font></b><br>" +
                            "Name: %s<br>Class: %s<br>Health: %d<br>Power: %d</html>",
                    pc.getName(),
                    pc.getClass().getSimpleName(),
                    pc.getHealth(),
                    pc.getPower()
            );
        }
        else if (realEntity instanceof Enemy e) {
            String elementInfo = "";
            if (e instanceof MagicAttacker ma) {
                elementInfo = String.format("<br>Element: %s", ma.getElement());
            }
            message = String.format(
                    "<html><b><font size='+1'>Enemy</font></b><br>" +
                            "Type: %s<br>Health: %d<br>Power: %d%s</html>",
                    e.getClass().getSimpleName(),
                    e.getHealth(),
                    e.getPower(),
                    elementInfo
            );
        }
        else if (realEntity instanceof Potion p) {
            message = String.format(
                    "<html><b><font size='+1'>Potion</font></b><br>" +
                            "Type: %s<br>Effect: +%d</html>",
                    p.getClass().getSimpleName(),
                    p.getIncreaseAmount()
            );
        }
        else if (realEntity != null) {
            message = String.format(
                    "<html><b><font size='+1'>Entity</font></b><br>" +
                            "Type: %s</html>",
                    realEntity.getClass().getSimpleName()
            );
        }
        else {
            message = "<html><b><font size='+1'>Empty tile</font></b></html>";
        }

        // 3) show it in a JPopupMenu
        if (activeStatsPopup != null) {
            activeStatsPopup.setVisible(false);
        }
        activeStatsPopup = new JPopupMenu();
        JLabel lbl = new JLabel(message);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(245, 245, 245));
        lbl.setForeground(Color.BLACK);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        activeStatsPopup.add(lbl);
        activeStatsPopup.setFocusable(false);
        activeStatsPopup.show(invoker, x, y);
    }




    public void setGlow(Position p, boolean red, boolean green) {
        JPanel cell = cellGrid[p.getRow()][p.getCol()];
        JLabel r = (JLabel)cell.getClientProperty("redHighlight");
        JLabel g = (JLabel)cell.getClientProperty("greenHighlight");
        if (r != null) r.setVisible(red);
        if (g != null) g.setVisible(green);
    }
    private void flashGreen(Position pos) {
        setGlow(pos, false, true);
        new javax.swing.Timer(200, e -> setGlow(pos, false, false)).start();
    }
    public int getEnemiesSlayed() {
        return EnemiesSlayed;
    }
    public void OpenInventory(PlayerCharacter player,JPanel panel) {
        controller.setPaused(true);

        boolean used = controller.handlePotionSelection(player, this);

        if (used) {
            UpdateStats(player);
            PotionsUsed++;
        }

        if (controller.getisInCombat() && used) {
            Combatant enemy = controller.getCurrentEnemy();
            if (enemy != null && !enemy.isDead()) {
                CombatSystem.resolveCombat(enemy, player, CombatSystem.PlayerCombatChoices.Attack);

                if (player.isDead()) {
                    controller.setInCombat(false);
                    controller.endGame();
                }
            }
        }
        if (controller.getisInCombat()) {
            Combatant enemy = controller.getCurrentEnemy();
            if(enemy instanceof GameEntity enemyEntity)
            {
                if (enemy != null && !enemy.isDead()) {
                    setGlow(player.getPosition(), true, false);
                    setGlow(enemyEntity.getPosition(), true, false);
                }
            }

        }
        UpdateMap();
        controller.setPaused(false);
        SwingUtilities.invokeLater(panel::requestFocusInWindow);
    }

    public void HandleAttack(PlayerCharacter player, JPanel mapPanel, GameMap map) {
        // 1) per‐turn reset
        CombatSystem.resetEnemyAttacks();
        controller.saveState();

        if (selectedTilePos == null) {
            JOptionPane.showMessageDialog(this, "No tile selected!");
            return;
        }

        int range = getAttackRange();
        if (player.getPosition().distanceTo(selectedTilePos) > range) {
            JOptionPane.showMessageDialog(this, "Target is out of range!");
            SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
            return;
        }

        GameEntity ent = map.getEntityAt(selectedTilePos);
        if (!(ent instanceof Combatant)) {
            JOptionPane.showMessageDialog(this, "No enemy at selected tile.");
            SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
            return;
        }
        Combatant target = (Combatant) ent;

        if (target == player) {
            JOptionPane.showMessageDialog(this, "You cannot attack yourself!");
            SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
            return;
        }

        Object lock = controller.getCombatLock();
        Position playerPos = player.getPosition();
        Position enemyPos  = new Position(selectedTilePos.getRow(), selectedTilePos.getCol());

        synchronized (lock) {
            // -- start new combat if needed --
            if (!controller.getisInCombat()) {
                controller.setCurrentEnemy(target);
                controller.setInCombat(true);
                Messages.BattleHasBegun();
                setGlow(playerPos, true, false);
                setGlow(enemyPos,  true, false);
                lock.notifyAll();
            } else {
                // ensure it’s the same foe
                Combatant cur = controller.getCurrentEnemy();
                Position curPos = (cur instanceof GameEntity ge ? ge.getPosition() : null);
                if (cur == null || cur.isDead() || !enemyPos.equals(curPos)) {
                    JOptionPane.showMessageDialog(this,
                            "You are already in combat with another enemy!");
                    SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
                    return;
                }
            }

            // -- player attacks --
            CombatSystem.resolveCombat(player, target, CombatSystem.PlayerCombatChoices.Attack);
            controller.refreshMap();

            // -- if enemy died --
            if (target.isDead()) {
                // remove only that one enemy
                map.removeEntity(enemyPos, (GameEntity) target);
                GameWorld.getInstance().removeEnemy(enemyPos);      // also remove from world list
                if (target instanceof Enemy dead) {
                    GameWorld.getInstance().spawnTreasure(dead);
                }

                // end fight
                controller.setInCombat(false);
                controller.setCurrentEnemy(null);
                lock.notifyAll();

                // clear glow
                setGlow(playerPos, false, false);
                setGlow(enemyPos,  false, false);

            } else {
                // let the enemy thread have its turn
                lock.notifyAll();
            }
        }

        // -- safety: if no adjacent live enemies, force‐exit combat --
        boolean anyLeft = GameWorld.getInstance()
                .getEnemies()
                .stream()
                .anyMatch(e -> !e.isDead()
                        && e.getPosition().distanceTo(playerPos) == 1);
        if (!anyLeft) {
            controller.setInCombat(false);
            controller.setCurrentEnemy(null);
            setGlow(playerPos, false, false);
        }

        // update UI
        UpdateStats(player);
        UpdateMap();
        SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
    }











    /**
     * Pops up the element‐switch menu for a Mage, unwrapping any decorator
     * so we can cast safely and still use the decorated instance for combat.
     */
    public void handleSwitchElement(PlayerCharacter ignored, JPanel mapPanel, JComponent invoker) {
        // 1) unwrap raw PlayerCharacter for type checks
        PlayerCharacter raw = controller.getPlayer();
        if (raw instanceof PlayerCharacterDecorator deco) {
            raw = deco.getBasePlayer();
        }

        // 2) only Mages get an element menu
        if (!(raw instanceof Mage mage)) {
            return;
        }

        controller.setPaused(true);
        JPopupMenu elementMenu = new JPopupMenu();
        String[] elements = { "Fire", "Ice", "Lightning", "Acid" };

        for (String element : elements) {
            JMenuItem item = new JMenuItem(element);
            item.addActionListener(ae -> {
                MagicElement selected = MagicElement.valueOf(element.toUpperCase());
                if (selected == mage.getElement()) {
                    JOptionPane.showMessageDialog(this, "You are already using this element!");
                    return;
                }

                // 3) change element on the raw Mage
                mage.changeElement(selected);

                // 4) update UI using the decorated player
                UpdateStats(controller.getPlayer());
                Messages.ElementChanged(selected);

                // 5) if in combat, enemy counter‐attacks the decorated player
                if (controller.getisInCombat()) {
                    Combatant enemy = controller.getCurrentEnemy();
                    if (enemy instanceof GameEntity enemyEntity && !enemy.isDead()) {
                        CombatSystem.resolveCombat(enemy, controller.getPlayer(),
                                CombatSystem.PlayerCombatChoices.Attack);
                        if (controller.getPlayer().isDead()) {
                            controller.setInCombat(false);
                            setGlow(controller.getPlayer().getPosition(), false, false);
                            setGlow(enemyEntity.getPosition(), false, false);
                            controller.endGame();
                            return;
                        }
                        // reapply glow
                        setGlow(controller.getPlayer().getPosition(), true, false);
                        setGlow(enemyEntity.getPosition(), true, false);
                    }
                }

                // 6) refresh map & unpause
                UpdateMap();
                controller.setPaused(false);
                SwingUtilities.invokeLater(mapPanel::requestFocusInWindow);
            });
            elementMenu.add(item);
        }

        elementMenu.show(invoker, 0, invoker.getHeight());
    }

    public void showFloatingDamage(Position pos, int damage, boolean isCritical) {
        JPanel cell = cellGrid[pos.getRow()][pos.getCol()];

        // Create the damage label
        JLabel dmgLabel = new JLabel("-" + damage);
        dmgLabel.setFont(new Font("Arial", Font.BOLD, 14));
        dmgLabel.setForeground(Color.RED);
        dmgLabel.setAlignmentX(0.5f);
        dmgLabel.setOpaque(false);

        // Move it slightly more up
        dmgLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        cell.add(dmgLabel, 0); // add to top z-index
        cell.revalidate();
        cell.repaint();

        // Animate up and fade out
        Timer timer = new Timer(20, null);
        final int[] steps = {0};
        timer.addActionListener(e -> {
            steps[0]++;
            dmgLabel.setLocation(dmgLabel.getX(), dmgLabel.getY() - 1);
            dmgLabel.setForeground(new Color(255, 0, 0, Math.max(255 - steps[0] * 10, 0)));
            if (steps[0] > 25) {
                cell.remove(dmgLabel);
                cell.revalidate();
                cell.repaint();
                timer.stop();
            }
        });
        timer.start();

        if (isCritical) {
            JLabel critLabel = new JLabel("Critical!");
            critLabel.setFont(new Font("Arial", Font.BOLD, 10)); // smaller size
            critLabel.setForeground(Color.ORANGE);
            critLabel.setAlignmentX(0.5f);
            critLabel.setOpaque(false);
            critLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0)); // more upward offset
            cell.add(critLabel, 0);
            cell.revalidate();
            cell.repaint();

            Timer critTimer = new Timer(20, null);
            final int[] critSteps = {0};
            critTimer.addActionListener(e -> {
                critSteps[0]++;
                critLabel.setLocation(critLabel.getX(), critLabel.getY() - 1);
                critLabel.setForeground(new Color(255, 165, 0, Math.max(255 - critSteps[0] * 10, 0)));
                if (critSteps[0] > 25) {
                    cell.remove(critLabel);
                    cell.revalidate();
                    cell.repaint();
                    critTimer.stop();
                }
            });
            critTimer.start();
        }
    }

    public void ResizeMainMenu(){
        setSize(Size, Size);
        setLocationRelativeTo(null);
    }

    public void setSelectedTile(Position pos) {
        this.selectedTilePos = pos;
        highlightSelectedCell(pos.getRow(), pos.getCol());
    }
    public void resetGuiState() {
        EnemiesSlayed = 0;
        PotionsUsed = 0;
        selectedTilePos = null;
        activePopupMenu = null;
        activeStatsPopup = null;

    }
    public void UpdateTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        String formatted = String.format("Time: %02d:%02d", minutes, seconds);
        timeLabel.setText(formatted);
    }

    public void rebuildMap() {
        // 1) remove old Map card
        for (Component c : mainPanel.getComponents()) {
            if (MAP_CARD.equals(((JComponent)c).getName())) {
                mainPanel.remove(c);
                break;
            }
        }
        // 2) re‐create and re‐add it
        JPanel newMap = MapPanel(currentMapSize);
        newMap.setName(MAP_CARD);
        AddGamePanel(newMap, MAP_CARD);
        // 3) show it and refresh
        SwitchToPanel(MAP_CARD);
        UpdateMap();
    }

    public void clearCurrentMapBackground() {
        this.currentMapBackground = null;
    }

    private PlayerCharacter getRawPlayer() {
        PlayerCharacter pc = controller.getPlayer();
        if (pc instanceof PlayerCharacterDecorator deco) {
            return deco.getBasePlayer();
        }
        return pc;
    }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MyGui gui = new MyGui(scanner);
        gui.AddGamePanel(gui.EndGamePanel(),"EndGamePanel");
        gui.SwitchToPanel("EndGamePanel");
    }

}
