package gui;

import entities.Cell;
import entities.Guard;
import entities.Player;
import entities.Thief;
import entities.Weapon;
import enums.CellType;
import enums.ItemType;
import enums.Direction;
import game.ActionResult;
import game.GameInitializer;
import game.GameState;
import game.GameStateManager;
import game.LevelManager;
import game.Vision;
import world.Grid;
import world.LevelDefinition;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/** The command center and tactical board for Ledger of Gold. */
public class GameWindow extends JFrame {
    private static final Color INK = new Color(7, 11, 17);
    private static final Color PANEL = new Color(15, 22, 30);
    private static final Color PANEL_LIGHT = new Color(22, 31, 41);
    private static final Color GOLD = new Color(232, 184, 76);
    private static final Color GOLD_BRIGHT = new Color(255, 220, 132);
    private static final Color MUTED = new Color(145, 158, 170);
    private static final Color TEXT = new Color(235, 239, 239);
    private static final Color TEAL = new Color(88, 205, 184);
    private static final Color RED = new Color(228, 91, 92);
    private static final Font DISPLAY = new Font("Georgia", Font.BOLD, 24);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);

    private final JPanel cards = new JPanel(new java.awt.CardLayout());
    private final Map<String, Image> sprites = new HashMap<>();
    private final Image backdrop;
    private GameStateManager manager;
    private GamePanel board;
    private JPanel gameScreen;
    private JLabel goldValue;
    private JLabel goldGoal;
    private JLabel livesValue;
    private JLabel threatValue;
    private JLabel actionMessage;
    private JProgressBar goldProgress;
    private JProgressBar integrityProgress;
    private JLabel integrityValue;
    private JLabel availableCount;
    private final Preferences progressStore = Preferences.userNodeForPackage(GameWindow.class);
    private int unlockedLevels = Math.max(1, Math.min(10, progressStore.getInt("unlockedLevels", 1)));
    private int moveCount;
    private boolean paused;
    private boolean missionPassed;

    public GameWindow(GameStateManager manager) {
        this.manager = manager;
        this.backdrop = loadImage("bg1.jpg");
        loadSprites();

        setTitle("Shadow Syndicate | Ledger of Gold");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 700));
        java.awt.Rectangle screen = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int width = Math.min(1500, screen.width - 36);
        int height = Math.min(960, screen.height - 36);
        setSize(Math.max(1080, width), Math.max(700, height));
        setLocationRelativeTo(null);

        cards.setBackground(INK);
        setContentPane(cards);
        showMainMenu();
        setVisible(true);
    }

    private void loadSprites() {
        sprites.put("PLAYER", loadImage("ninja.png"));
        sprites.put("GUARD", loadImage("prison-guard.png"));
        sprites.put("THIEF", loadImage("robber.png"));
        sprites.put("GOLD", loadImage("gold-bars.png"));
        sprites.put("EXIT", loadImage("exit.png"));
        sprites.put("WALL", loadImage("brick-wall.png"));
    }

    private Image loadImage(String name) {
        try {
            java.net.URL resource = getClass().getResource("/images/" + name);
            if (resource != null) return new ImageIcon(resource).getImage();
            File sourceAsset = new File("src/main/java/images/" + name);
            if (sourceAsset.isFile()) return new ImageIcon(sourceAsset.getPath()).getImage();
        } catch (RuntimeException ignored) {
            // The vector renderer below remains usable when optional art is missing.
        }
        return null;
    }

    private void showMainMenu() {
        paused = false;
        missionPassed = false;
        cards.removeAll();
        JPanel menu = new BackdropPanel(backdrop);
        menu.setLayout(new BorderLayout(36, 20));
        menu.setBorder(new EmptyBorder(24, 34, 18, 34));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(createBrand(), BorderLayout.WEST);
        JPanel topActions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 5));
        topActions.setOpaque(false);
        topActions.add(new QuietButton("FIELD GUIDE", () -> showHelpDialog(null)));
        topActions.add(new QuietButton("ABOUT", () -> showAboutDialog()));
        top.add(topActions, BorderLayout.EAST);
        menu.add(top, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 22);
        c.gridx = 0;
        c.weightx = 1;
        content.add(createHero(), c);
        c.gridx = 1;
        c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 0);
        content.add(createMissionSelect(), c);
        menu.add(content, BorderLayout.CENTER);

        JLabel footer = new JLabel("CLASSIFIED OPERATIONS  /  EASTERN DISTRICT  /  BUILD 01.26", SwingConstants.LEFT);
        footer.setFont(new Font("Segoe UI", Font.BOLD, 10));
        footer.setForeground(new Color(185, 192, 194));
        menu.add(footer, BorderLayout.SOUTH);
        cards.add(menu, "MENU");
        showCard("MENU");
    }

    private JPanel createBrand() {
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        JPanel emblem = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                quality(g2);
                g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), 32));
                g2.fillOval(1, 1, 43, 43);
                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawOval(2, 2, 41, 41);
                g2.setFont(new Font("Georgia", Font.BOLD, 24));
                g2.drawString("S", 15, 31);
                g2.dispose();
            }
        };
        emblem.setOpaque(false);
        emblem.setPreferredSize(new Dimension(45, 45));
        JLabel name = new JLabel("SHADOW SYNDICATE");
        name.setFont(new Font("Segoe UI", Font.BOLD, 15));
        name.setForeground(TEXT);
        JLabel sub = new JLabel("LEDGER OF GOLD  ·  TACTICAL STEALTH");
        sub.setFont(new Font("Segoe UI", Font.BOLD, 9));
        sub.setForeground(GOLD);
        JPanel words = new JPanel();
        words.setOpaque(false);
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        words.add(Box.createVerticalGlue());
        words.add(name);
        words.add(Box.createVerticalStrut(3));
        words.add(sub);
        words.add(Box.createVerticalGlue());
        brand.add(emblem, BorderLayout.WEST);
        brand.add(words, BorderLayout.CENTER);
        return brand;
    }

    private JPanel createHero() {
        JPanel hero = new JPanel();
        hero.setOpaque(false);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        JLabel eyebrow = label("A QUIET ENTRY. A CLEAN GETAWAY.", 11, GOLD, true);
        JLabel title = new JLabel("SHADOW");
        title.setFont(new Font("Georgia", Font.BOLD, 68));
        title.setForeground(TEXT);
        JLabel title2 = new JLabel("SYNDICATE");
        title2.setFont(new Font("Georgia", Font.BOLD, 68));
        title2.setForeground(TEXT);
        JLabel ledger = new JLabel("LEDGER  OF  GOLD");
        ledger.setFont(new Font("Georgia", Font.BOLD, 24));
        ledger.setForeground(GOLD_BRIGHT);
        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.add(title);
        titleGroup.add(title2);
        titleGroup.add(Box.createVerticalStrut(5));
        titleGroup.add(ledger);

        JLabel description = new JLabel("<html>Slip through the palace vaults, read the patrols,<br>and leave with the ledger before the alarms close in.</html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        description.setForeground(new Color(211, 218, 218));
        JPanel facts = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        facts.setOpaque(false);
        facts.add(new FactChip("10 OPERATIONS"));
        facts.add(new FactChip("TURN BASED"));
        facts.add(new FactChip("STEALTH + HEIST"));

        ActionButton deploy = new ActionButton("BEGIN OPERATION", "Choose a mission to deploy", GOLD, INK, () -> startLevel(1));
        deploy.setPreferredSize(new Dimension(242, 54));
        deploy.setMaximumSize(new Dimension(242, 54));
        QuietButton guide = new QuietButton("HOW TO PLAY  →", () -> showHelpDialog(null));
        guide.setAlignmentX(LEFT_ALIGNMENT);

        hero.add(Box.createVerticalGlue());
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        titleGroup.setAlignmentX(LEFT_ALIGNMENT);
        description.setAlignmentX(LEFT_ALIGNMENT);
        facts.setAlignmentX(LEFT_ALIGNMENT);
        deploy.setAlignmentX(LEFT_ALIGNMENT);
        hero.add(eyebrow);
        hero.add(Box.createVerticalStrut(16));
        hero.add(titleGroup);
        hero.add(Box.createVerticalStrut(20));
        hero.add(description);
        hero.add(Box.createVerticalStrut(22));
        hero.add(facts);
        hero.add(Box.createVerticalStrut(25));
        hero.add(deploy);
        hero.add(Box.createVerticalStrut(9));
        hero.add(guide);
        hero.add(Box.createVerticalGlue());
        return hero;
    }

    private JPanel createMissionSelect() {
        RoundedPanel panel = new RoundedPanel(PANEL, new Color(222, 182, 96, 100), 22);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(20, 20, 18, 20));
        panel.setPreferredSize(new Dimension(370, 545));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = label("MISSION SELECT", 15, TEXT, true);
        availableCount = label(String.format("%02d / 10 AVAILABLE", unlockedLevels), 10, GOLD, true);
        heading.add(title, BorderLayout.WEST);
        heading.add(availableCount, BorderLayout.EAST);
        panel.add(heading, BorderLayout.NORTH);

        JPanel list = new JPanel(new GridLayout(0, 1, 0, 8));
        list.setOpaque(false);
        for (int id = 1; id <= LevelManager.count(); id++) {
            LevelDefinition level = LevelManager.get(id);
            list.add(missionCard(id, level.name.toUpperCase(), level.theme + " DISTRICT", level.guards.size() + " GUARDS  ·  " + level.cols() + " × " + level.rows(), new Color(179, 139, 64)));
        }
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(list, javax.swing.JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        panel.add(scroll, BorderLayout.CENTER);
        JLabel hint = label("COMPLETE AN OPERATION TO UNLOCK THE NEXT", 9, MUTED, true);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(hint, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel missionCard(int id, String title, String detail, String meta, Color accent) {
        boolean locked = id > unlockedLevels;
        RoundedPanel card = new RoundedPanel(new Color(9, 14, 20, 225), new Color(255, 255, 255, locked ? 15 : 30), 14);
        card.setLayout(new BorderLayout(11, 2));
        card.setBorder(new EmptyBorder(12, 13, 11, 12));
        JPanel stripe = new JPanel();
        stripe.setBackground(locked ? new Color(77, 87, 94) : accent);
        stripe.setPreferredSize(new Dimension(4, 60));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel number = label(String.format("OPERATION 0%d", id), 9, locked ? MUTED : GOLD, true);
        JLabel name = label(title, 13, locked ? MUTED : TEXT, true);
        JLabel desc = label(detail, 10, new Color(174, 185, 187), false);
        JLabel info = label(meta, 9, locked ? new Color(106, 116, 122) : accent, true);
        text.add(number);
        text.add(Box.createVerticalStrut(4));
        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(desc);
        text.add(Box.createVerticalStrut(6));
        text.add(info);
        card.add(stripe, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        ActionButton launch = new ActionButton(locked ? "LOCKED" : "DEPLOY", locked ? "Clear the prior operation" : "Start " + title, locked ? new Color(51, 59, 64) : GOLD, locked ? MUTED : INK, () -> startLevel(id));
        launch.setEnabled(!locked);
        launch.setPreferredSize(new Dimension(92, 34));
        card.add(launch, BorderLayout.EAST);
        return card;
    }

    private void startLevel(int levelId) {
        manager = new GameStateManager(GameInitializer.initializeGame(levelId));
        moveCount = 0;
        paused = false;
        missionPassed = false;
        buildGameScreen(levelId);
        showCard("GAME");
        SwingUtilities.invokeLater(() -> gameScreen.requestFocusInWindow());
    }

    private void buildGameScreen(int levelId) {
        GameState state = manager.getState();
        gameScreen = new JPanel(new BorderLayout(0, 0));
        gameScreen.setBackground(INK);
        gameScreen.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel topbar = new JPanel(new BorderLayout(16, 0));
        topbar.setOpaque(false);
        topbar.setBorder(new EmptyBorder(4, 0, 13, 0));
        topbar.add(createBrand(), BorderLayout.WEST);
        JPanel sector = new JPanel();
        sector.setOpaque(false);
        sector.setLayout(new BoxLayout(sector, BoxLayout.Y_AXIS));
        JLabel op = label(String.format("OPERATION 0%d", levelId), 10, GOLD, true);
        JLabel sectorName = label(levelName(levelId), 17, TEXT, true);
        sector.add(op);
        sector.add(Box.createVerticalStrut(3));
        sector.add(sectorName);
        topbar.add(sector, BorderLayout.CENTER);
        JPanel topActions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 4));
        topActions.setOpaque(false);
        topActions.add(new QuietButton("FIELD GUIDE  H", () -> showHelpDialog(gameScreen)));
        topActions.add(new ActionButton("PAUSE  Esc", "Pause the operation", PANEL_LIGHT, TEXT, this::togglePause));
        topbar.add(topActions, BorderLayout.EAST);
        gameScreen.add(topbar, BorderLayout.NORTH);

        JPanel frame = new JPanel(new BorderLayout(14, 0));
        frame.setOpaque(false);
        frame.add(createObjectivePanel(state), BorderLayout.WEST);
        board = new GamePanel();
        frame.add(board, BorderLayout.CENTER);
        frame.add(createOperativePanel(state), BorderLayout.EAST);
        gameScreen.add(frame, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 0, 0, 0));
        actionMessage = label("INFILTRATION READY  ·  Secure the gold quota, then reach extraction.", 12, new Color(191, 202, 204), false);
        footer.add(actionMessage, BorderLayout.CENTER);
        JPanel controls = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(new KeyCap("W")); controls.add(new KeyCap("A")); controls.add(new KeyCap("S")); controls.add(new KeyCap("D"));
        JLabel movement = label("MOVE", 9, MUTED, true);
        controls.add(movement);
        controls.add(Box.createHorizontalStrut(5));
        controls.add(new KeyCap("R"));
        controls.add(label("RESTART", 9, MUTED, true));
        controls.add(Box.createHorizontalStrut(10));
        controls.add(new QuietButton("MAIN MENU", this::confirmMainMenu));
        footer.add(controls, BorderLayout.EAST);
        gameScreen.add(footer, BorderLayout.SOUTH);

        bindKeys();
        refreshHud();
        cards.add(gameScreen, "GAME");
    }

    private JPanel createObjectivePanel(GameState state) {
        RoundedPanel panel = new RoundedPanel(PANEL, new Color(255, 255, 255, 20), 16);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(17, 15, 16, 15));
        panel.setPreferredSize(new Dimension(206, 0));
        panel.add(label("MISSION BRIEF", 10, GOLD, true));
        panel.add(Box.createVerticalStrut(14));
        panel.add(label("THE SCORE", 12, TEXT, true));
        panel.add(Box.createVerticalStrut(5));
        JPanel goldRow = new JPanel(new BorderLayout());
        goldRow.setOpaque(false);
        goldValue = label("0", 28, GOLD_BRIGHT, true);
        goldGoal = label("/ " + requiredGold(state), 12, MUTED, true);
        goldRow.add(goldValue, BorderLayout.WEST);
        goldRow.add(goldGoal, BorderLayout.SOUTH);
        panel.add(goldRow);
        panel.add(Box.createVerticalStrut(10));
        goldProgress = progressBar(GOLD);
        panel.add(goldProgress);
        panel.add(Box.createVerticalStrut(7));
        panel.add(label("GOLD QUOTA", 9, MUTED, true));
        panel.add(Box.createVerticalStrut(20));
        panel.add(divider());
        panel.add(Box.createVerticalStrut(16));
        panel.add(label("PRIMARY OBJECTIVE", 9, GOLD, true));
        panel.add(Box.createVerticalStrut(8));
        panel.add(wrapLabel("Collect " + requiredGold(state) + " gold to unlock extraction.", TEXT, 12));
        panel.add(Box.createVerticalStrut(13));
        panel.add(wrapLabel("Reach the green exit once the quota is met.", new Color(179, 193, 190), 11));
        panel.add(Box.createVerticalGlue());
        panel.add(divider());
        panel.add(Box.createVerticalStrut(13));
        panel.add(label("TURN", 9, MUTED, true));
        JLabel turn = label("000", 21, TEXT, true);
        turn.setName("turnCounter");
        panel.add(turn);
        panel.add(Box.createVerticalStrut(4));
        panel.add(label("Every move advances patrols.", 9, MUTED, false));
        return panel;
    }

    private JPanel createOperativePanel(GameState state) {
        RoundedPanel panel = new RoundedPanel(PANEL, new Color(255, 255, 255, 20), 16);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(17, 15, 16, 15));
        panel.setPreferredSize(new Dimension(215, 0));
        panel.add(label("OPERATIVE", 10, GOLD, true));
        panel.add(Box.createVerticalStrut(13));
        JPanel lives = new JPanel(new BorderLayout());
        lives.setOpaque(false);
        lives.add(label("LIVES", 10, MUTED, true), BorderLayout.WEST);
        livesValue = label("● ● ●", 15, RED, true);
        lives.add(livesValue, BorderLayout.EAST);
        panel.add(lives);
        panel.add(Box.createVerticalStrut(17));
        panel.add(divider());
        panel.add(Box.createVerticalStrut(14));
        JPanel integrityHead = new JPanel(new BorderLayout());
        integrityHead.setOpaque(false);
        integrityHead.add(label("BLADE INTEGRITY", 9, MUTED, true), BorderLayout.WEST);
        integrityValue = label("100%", 10, TEAL, true);
        integrityHead.add(integrityValue, BorderLayout.EAST);
        panel.add(integrityHead);
        panel.add(Box.createVerticalStrut(7));
        integrityProgress = progressBar(TEAL);
        panel.add(integrityProgress);
        panel.add(Box.createVerticalStrut(17));
        panel.add(divider());
        panel.add(Box.createVerticalStrut(14));
        panel.add(label("THREAT LEVEL", 9, MUTED, true));
        panel.add(Box.createVerticalStrut(5));
        threatValue = label("0 GUARDS  /  0 RIVALS", 11, TEXT, true);
        panel.add(threatValue);
        panel.add(Box.createVerticalStrut(15));
        panel.add(divider());
        panel.add(Box.createVerticalStrut(14));
        panel.add(label("FIELD NOTES", 9, GOLD, true));
        panel.add(Box.createVerticalStrut(8));
        panel.add(wrapLabel("Red lanes show guard sight. Amber lanes show rival sight. Walls break line of sight.", new Color(176, 188, 189), 10));
        panel.add(Box.createVerticalGlue());
        panel.add(new QuietButton("OPEN FIELD GUIDE  H", () -> showHelpDialog(gameScreen)));
        return panel;
    }

    private void bindKeys() {
        bind("UP", "moveUp", () -> move(Direction.UP));
        bind("W", "moveUpW", () -> move(Direction.UP));
        bind("DOWN", "moveDown", () -> move(Direction.DOWN));
        bind("S", "moveDownS", () -> move(Direction.DOWN));
        bind("LEFT", "moveLeft", () -> move(Direction.LEFT));
        bind("A", "moveLeftA", () -> move(Direction.LEFT));
        bind("RIGHT", "moveRight", () -> move(Direction.RIGHT));
        bind("D", "moveRightD", () -> move(Direction.RIGHT));
        bind("R", "retry", this::restartCurrentLevel);
        bind("SPACE", "wait", () -> { if (!paused && !missionPassed) report(manager.waitTurn()); });
        bind("Z", "rewind", () -> { if (!paused && !missionPassed) report(manager.rewind()); });
        bind("1", "smoke", () -> { if (!paused && !missionPassed) report(manager.dropSmoke()); });
        bind("2", "lure", () -> { if (!paused && !missionPassed) report(manager.throwLure(manager.getState().getPlayer().getFacing())); });
        bind("3", "dash", () -> { if (!paused && !missionPassed) report(manager.dash(manager.getState().getPlayer().getFacing())); });
        bind("ESCAPE", "pause", this::togglePause);
        bind("H", "help", () -> showHelpDialog(gameScreen));
    }

    private void bind(String key, String name, Runnable action) {
        gameScreen.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        gameScreen.getActionMap().put(name, new javax.swing.AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { action.run(); }
        });
    }

    private void move(Direction direction) {
        if (paused || missionPassed || manager == null) return;
        report(manager.movePlayer(direction));
    }

    private void report(ActionResult result) {
        moveCount = manager.getState().getTurn();
        String message = "PATROL MOVED  ·  Continue toward the gold.";
        for (game.GameEvent event : result.getEvents()) {
            if (event.type != game.GameEvent.Type.STEP) message = event.type.name().replace('_', ' ') + (event.value > 0 ? "  " + event.value : "");
        }
        actionMessage.setText(message);
        if (manager.getState().isWon()) {
            missionPassed = true;
            unlockedLevels = Math.min(10, Math.max(unlockedLevels, manager.getState().getCurrentLevelId() + 1));
            progressStore.putInt("unlockedLevels", unlockedLevels);
            actionMessage.setText("LEDGER SECURED  ·  Operation complete. Press Esc to return to command.");
        } else if (manager.getState().isGameOver()) {
            actionMessage.setText("OPERATION FAILED  ·  Press Esc to return to command.");
        }
        refreshHud();
        board.repaint();
    }

    private void refreshHud() {
        GameState state = manager.getState();
        goldValue.setText(String.format("%03d", state.getPlayer().getGold()));
        goldGoal.setText("/ " + requiredGold(state));
        int progress = requiredGold(state) <= 0 ? 100 : Math.min(100, state.getPlayer().getGold() * 100 / requiredGold(state));
        goldProgress.setValue(progress);
        livesValue.setText(livesDisplay(state.getPlayer().getLives()));
        Weapon weapon = state.getPlayer().getWeapon();
        int integrity = weapon == null ? 0 : weapon.getEffectiveness();
        integrityProgress.setValue(integrity);
        integrityProgress.setForeground(integrity < 30 ? RED : TEAL);
        integrityValue.setText(weapon == null ? "BROKEN" : integrity + "%");
        integrityValue.setForeground(integrity < 30 ? RED : TEAL);
        threatValue.setText(aliveCount(state.getGuards()) + " GUARDS  /  " + aliveCount(state.getThieves()) + " RIVALS");
        JLabel turns = (JLabel) findNamed(gameScreen, "turnCounter");
        if (turns != null) turns.setText(String.format("%03d", moveCount));
    }

    private int requiredGold(GameState state) {
        return state.getRequiredGoldToExtract();
    }

    private String livesDisplay(int lives) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) result.append(' ');
            result.append(i < lives ? "●" : "○");
        }
        return result.toString();
    }

    private int aliveCount(java.util.List<? extends Object> entities) {
        int count = 0;
        for (Object entity : entities) {
            if (entity instanceof Guard && ((Guard) entity).isAlive()) count++;
            if (entity instanceof Thief && ((Thief) entity).isAlive()) count++;
        }
        return count;
    }

    private JComponent findNamed(java.awt.Container parent, String name) {
        for (java.awt.Component child : parent.getComponents()) {
            if (child instanceof JComponent && name.equals(((JComponent) child).getName())) return (JComponent) child;
            if (child instanceof java.awt.Container) {
                JComponent found = findNamed((java.awt.Container) child, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void togglePause() {
        if (gameScreen == null || manager == null) return;
        if (missionPassed || manager.getState().isGameOver()) {
            showMainMenu();
            return;
        }
        paused = !paused;
        if (paused) showPauseDialog();
        else {
            actionMessage.setText("OPERATION RESUMED  ·  Watch the patrol lanes.");
            board.repaint();
        }
    }

    private void restartCurrentLevel() {
        if (manager == null) return;
        JDialog dialog = createDialog("RESTART OPERATION?", 430, 260);
        JPanel body = dialogBody();
        body.add(label("This run will reset to the insertion point.", 13, TEXT, false));
        body.add(Box.createVerticalStrut(18));
        body.add(new ActionButton("RESTART OPERATION", "Begin this operation again", GOLD, INK, () -> {
            int levelId = manager.getState().getCurrentLevelId();
            dialog.dispose();
            startLevel(levelId);
        }));
        body.add(Box.createVerticalStrut(8));
        body.add(new QuietButton("KEEP PLAYING", dialog::dispose));
        dialog.add(body, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void showPauseDialog() {
        JDialog dialog = createDialog("OPERATION PAUSED", 430, 310);
        JPanel body = dialogBody();
        body.add(label("Your position is secure while the operation is paused.", 13, TEXT, false));
        body.add(Box.createVerticalStrut(18));
        body.add(new ActionButton("RESUME OPERATION", "Return to the board", GOLD, INK, () -> {
            dialog.dispose(); paused = false; actionMessage.setText("OPERATION RESUMED  ·  Watch the patrol lanes."); board.repaint();
        }));
        body.add(Box.createVerticalStrut(9));
        body.add(new QuietButton("RETURN TO COMMAND", () -> { dialog.dispose(); showMainMenu(); }));
        dialog.add(body, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void confirmMainMenu() {
        if (manager == null) { showMainMenu(); return; }
        JDialog dialog = createDialog("ABORT OPERATION?", 430, 260);
        JPanel body = dialogBody();
        body.add(label("Current mission progress will be lost.", 13, TEXT, false));
        body.add(Box.createVerticalStrut(18));
        body.add(new ActionButton("RETURN TO COMMAND", "Leave this run", RED, Color.WHITE, () -> { dialog.dispose(); showMainMenu(); }));
        body.add(Box.createVerticalStrut(8));
        body.add(new QuietButton("KEEP PLAYING", dialog::dispose));
        dialog.add(body, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void showHelpDialog(java.awt.Component owner) {
        JDialog dialog = createDialog("FIELD GUIDE", 560, 470);
        JPanel body = dialogBody();
        body.add(label("READ THE ROOM. TAKE ONLY WHAT YOU NEED.", 10, GOLD, true));
        body.add(Box.createVerticalStrut(16));
        body.add(guideRow("01", "MOVE QUIETLY", "Arrow keys or WASD move one tile. Every step advances active patrols."));
        body.add(guideRow("02", "STAY OUT OF SIGHT", "Red tiles are guard vision. Amber tiles are rival vision. Walls block sight."));
        body.add(guideRow("03", "SECURE THE LEDGER", "Collect at least 80% of the level's gold, then reach the marked exit."));
        body.add(guideRow("04", "WATCH YOUR BLADE", "A successful fight wears down your blade. An ambush costs a life."));
        body.add(Box.createVerticalStrut(12));
        body.add(new ActionButton("BACK TO OPERATION", "Close field guide", GOLD, INK, dialog::dispose));
        dialog.add(body, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private JPanel guideRow(String number, String title, String detail) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        JLabel num = label(number, 15, GOLD, true);
        num.setPreferredSize(new Dimension(30, 22));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(label(title, 11, TEXT, true));
        text.add(Box.createVerticalStrut(4));
        text.add(wrapLabel(detail, MUTED, 11));
        row.add(num, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.setBorder(new EmptyBorder(0, 0, 14, 0));
        return row;
    }

    private void showAboutDialog() {
        JDialog dialog = createDialog("THE LEDGER", 475, 330);
        JPanel body = dialogBody();
        body.add(label("A TACTICAL STEALTH HEIST", 10, GOLD, true));
        body.add(Box.createVerticalStrut(12));
        body.add(wrapLabel("Shadow Syndicate is a turn based stealth prototype about reading patrol routes, managing risk, and extracting a valuable ledger. Three operations take you from the old quarter to the grand vault.", TEXT, 14));
        body.add(Box.createVerticalStrut(14));
        body.add(wrapLabel("DESIGN PILLARS", GOLD_BRIGHT, 10));
        body.add(Box.createVerticalStrut(6));
        body.add(wrapLabel("Deterministic state transitions  ·  Clear tactical feedback  ·  A focused, replayable heist loop", MUTED, 12));
        body.add(Box.createVerticalStrut(21));
        body.add(new ActionButton("BACK TO COMMAND", "Close", GOLD, INK, dialog::dispose));
        dialog.add(body, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private JDialog createDialog(String title, int width, int height) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setUndecorated(true);
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(this);
        RoundedPanel shell = new RoundedPanel(PANEL, new Color(227, 182, 82), 22);
        shell.setLayout(new BorderLayout(0, 14));
        shell.setBorder(new EmptyBorder(22, 24, 22, 24));
        JLabel heading = label(title, 16, GOLD_BRIGHT, true);
        shell.add(heading, BorderLayout.NORTH);
        dialog.setContentPane(shell);
        return dialog;
    }

    private JPanel dialogBody() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        return body;
    }

    private void showCard(String name) {
        ((java.awt.CardLayout) cards.getLayout()).show(cards, name);
        cards.revalidate();
        cards.repaint();
    }

    private String levelName(int level) {
        return LevelManager.get(level).name;
    }

    private JLabel label(String text, int size, Color color, boolean bold) {
        JLabel result = new JLabel(text);
        result.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        result.setForeground(color);
        return result;
    }

    private JLabel wrapLabel(String text, Color color, int size) {
        JLabel result = new JLabel("<html><div style='width:150px'>" + text + "</div></html>");
        result.setFont(new Font("Segoe UI", Font.PLAIN, size));
        result.setForeground(color);
        return result;
    }

    private JProgressBar progressBar(Color color) {
        JProgressBar progress = new JProgressBar(0, 100);
        progress.setValue(0);
        progress.setPreferredSize(new Dimension(120, 9));
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 9));
        progress.setBorderPainted(false);
        progress.setStringPainted(false);
        progress.setBackground(new Color(37, 47, 55));
        progress.setForeground(color);
        return progress;
    }

    private JComponent divider() {
        JPanel line = new JPanel();
        line.setOpaque(true);
        line.setBackground(new Color(255, 255, 255, 22));
        line.setPreferredSize(new Dimension(10, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return line;
    }

    private class GamePanel extends JPanel {
        private GamePanel() {
            setOpaque(false);
            setMinimumSize(new Dimension(500, 500));
            setFocusable(true);
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            int rows = manager.getState().getGrid().getRows();
            int cols = manager.getState().getGrid().getCols();
            int tile = Math.max(12, Math.min((getWidth() - 38) / cols, (getHeight() - 38) / rows));
            int boardWidth = tile * cols;
            int boardHeight = tile * rows;
            int left = (getWidth() - boardWidth) / 2;
            int top = (getHeight() - boardHeight) / 2;

            g.setColor(new Color(0, 0, 0, 90));
            g.fill(new RoundRectangle2D.Float(left - 12, top - 12, boardWidth + 24, boardHeight + 24, 24, 24));
            g.setPaint(new GradientPaint(left, top, new Color(24, 34, 43), left, top + boardHeight, new Color(9, 15, 21)));
            g.fill(new RoundRectangle2D.Float(left - 9, top - 9, boardWidth + 18, boardHeight + 18, 21, 21));
            g.setColor(new Color(222, 185, 111, 110));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new RoundRectangle2D.Float(left - 9, top - 9, boardWidth + 18, boardHeight + 18, 21, 21));

            drawCells(g, left, top, tile);
            drawSight(g, left, top, tile);
            drawActors(g, left, top, tile);
            if (paused) drawOverlay(g, "OPERATION PAUSED", "Press Esc to resume", GOLD);
            if (missionPassed) drawOverlay(g, "LEDGER SECURED", "Operation complete  ·  Press Esc to return", TEAL);
            else if (manager.getState().isGameOver()) drawOverlay(g, "OPERATION FAILED", "Press Esc to return to command", RED);
            g.dispose();
        }

        private void drawCells(Graphics2D g, int left, int top, int tile) {
            Grid grid = manager.getState().getGrid();
            for (int r = 0; r < grid.getRows(); r++) {
                for (int c = 0; c < grid.getCols(); c++) {
                    Cell cell = grid.getCell(r, c);
                    int x = left + c * tile + 2;
                    int y = top + r * tile + 2;
                    int size = tile - 4;
                    if (cell.getType() == CellType.WALL) drawWall(g, x, y, size, r, c);
                    else drawFloor(g, x, y, size, r, c);
                    if (cell.getGold() > 0) drawGold(g, x, y, size);
                    if (cell.getType() == CellType.CRATE) tint(g, x, y, size, new Color(150, 105, 55));
                    if (cell.getType() == CellType.DOOR) tint(g, x, y, size, new Color(60, 110, 190));
                    if (cell.getType() == CellType.SHADOW) tint(g, x, y, size, new Color(4, 6, 12));
                    if (cell.getType() == CellType.TERMINAL) tint(g, x, y, size, new Color(60, 160, 170));
                    if (cell.getItem() == ItemType.KEYCARD) tint(g, x + size / 4, y + size / 4, size / 2, new Color(90, 170, 255));
                    if (cell.getItem() == ItemType.LEDGER) tint(g, x + size / 4, y + size / 4, size / 2, Color.WHITE);
                    if (manager.getState().isLaserActive(r, c)) tint(g, x + size / 3, y, size / 3, RED);
                    if (cell.getType() == CellType.EXIT) drawExit(g, x, y, size);
                }
            }
        }

        private void tint(Graphics2D g, int x, int y, int size, Color color) {
            g.setColor(color);
            g.fillRoundRect(x, y, size, size, 5, 5);
        }

        private void drawFloor(Graphics2D g, int x, int y, int size, int row, int col) {
            Color base = ((row + col) % 2 == 0) ? new Color(35, 48, 53) : new Color(31, 43, 49);
            g.setColor(base);
            g.fillRoundRect(x, y, size, size, 5, 5);
            g.setColor(new Color(197, 208, 191, 14));
            g.drawLine(x + 4, y + size / 2, x + size - 4, y + size / 2);
            g.setColor(new Color(2, 7, 11, 65));
            g.drawRoundRect(x, y, size, size, 5, 5);
        }

        private void drawWall(Graphics2D g, int x, int y, int size, int row, int col) {
            Color topColor = new Color(99, 86, 69);
            Color bottomColor = new Color(45, 43, 40);
            g.setPaint(new GradientPaint(x, y, topColor, x, y + size, bottomColor));
            g.fillRoundRect(x, y, size, size, 5, 5);
            g.setColor(new Color(232, 205, 150, 68));
            g.drawLine(x + 2, y + 2, x + size - 3, y + 2);
            g.setColor(new Color(17, 19, 18, 170));
            g.drawLine(x + 2, y + size - 2, x + size - 3, y + size - 2);
            if (size > 25) {
                g.setColor(new Color(36, 32, 28, 95));
                g.drawLine(x + size / 2, y + 4, x + size / 2, y + size / 2);
                if ((row + col) % 2 == 0) g.drawLine(x + 4, y + size / 2, x + size / 2, y + size / 2);
                else g.drawLine(x + size / 2, y + size / 2, x + size - 4, y + size / 2);
            }
            g.setColor(new Color(3, 6, 9, 120));
            g.drawRoundRect(x, y, size, size, 5, 5);
        }

        private void drawGold(Graphics2D g, int x, int y, int size) {
            int d = Math.max(11, size / 2);
            int bx = x + (size - d) / 2;
            int by = y + (size - d) / 2;
            g.setColor(new Color(249, 195, 76, 45));
            g.fillOval(bx - 3, by - 3, d + 6, d + 6);
            Image icon = sprites.get("GOLD");
            if (icon != null && size >= 24) g.drawImage(icon, bx, by, d, d, this);
            else {
                g.setPaint(new GradientPaint(bx, by, new Color(255, 229, 137), bx, by + d, new Color(188, 119, 31)));
                int[] xs = {bx + d / 6, bx + d * 5 / 6, bx + d, bx + d / 4};
                int[] ys = {by, by, by + d * 2 / 3, by + d};
                g.fillPolygon(xs, ys, 4);
                g.setColor(new Color(255, 248, 197));
                g.drawLine(bx + d / 4, by + d / 3, bx + d * 3 / 4, by + d / 3);
            }
        }

        private void drawExit(Graphics2D g, int x, int y, int size) {
            int d = Math.max(13, size - 8);
            int bx = x + (size - d) / 2;
            int by = y + (size - d) / 2;
            g.setColor(new Color(84, 226, 184, 34));
            g.fillOval(bx - 4, by - 4, d + 8, d + 8);
            g.setColor(new Color(81, 220, 178, 200));
            g.setStroke(new BasicStroke(2f));
            g.drawOval(bx, by, d, d);
            g.setColor(new Color(81, 220, 178, 55));
            g.fillOval(bx + 3, by + 3, d - 6, d - 6);
            Image icon = sprites.get("EXIT");
            if (icon != null && size >= 26) g.drawImage(icon, bx + 3, by + 3, d - 6, d - 6, this);
            else {
                g.setColor(new Color(194, 255, 233));
                g.fillOval(bx + d / 3, by + d / 3, d / 3, d / 3);
            }
        }

        private void drawSight(Graphics2D g, int left, int top, int tile) {
            int[][] threat = Vision.threatMap(manager.getState());
            Color[] colors = {null, new Color(170, 90, 230, 80), new Color(238, 181, 66, 80), new Color(224, 75, 72, 95)};
            for (int r = 0; r < threat.length; r++) {
                for (int c = 0; c < threat[r].length; c++) {
                    if (threat[r][c] > 0) tint(g, left + c * tile + 2, top + r * tile + 2, tile - 4, colors[threat[r][c]]);
                }
            }
        }

        private void drawActors(Graphics2D g, int left, int top, int tile) {
            GameState state = manager.getState();
            for (Guard guard : state.getGuards()) if (guard.isAlive()) drawActor(g, "GUARD", guard.getCol(), guard.getRow(), left, top, tile, RED);
            for (Thief thief : state.getThieves()) if (thief.isAlive()) drawActor(g, "THIEF", thief.getCol(), thief.getRow(), left, top, tile, GOLD);
            Player player = state.getPlayer();
            drawActor(g, "PLAYER", player.getX(), player.getY(), left, top, tile, TEAL);
        }

        private void drawActor(Graphics2D g, String type, int col, int row, int left, int top, int tile, Color accent) {
            int x = left + col * tile + 2;
            int y = top + row * tile + 2;
            int size = tile - 4;
            g.setColor(new Color(0, 0, 0, 110));
            g.fillOval(x + 2, y + 3, size - 3, size - 3);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 76));
            g.fillOval(x + 1, y + 1, size - 2, size - 2);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 170));
            g.setStroke(new BasicStroke(1.3f));
            g.drawOval(x + 1, y + 1, size - 2, size - 2);
            Image sprite = sprites.get(type);
            int inset = Math.max(3, tile / 8);
            if (sprite != null) g.drawImage(sprite, x + inset, y + inset, size - inset * 2, size - inset * 2, this);
            else drawActorGlyph(g, type, x, y, size, accent);
        }

        private void drawActorGlyph(Graphics2D g, String type, int x, int y, int size, Color accent) {
            g.setColor(new Color(18, 22, 26));
            g.fillOval(x + size / 3, y + size / 8, size / 3, size / 3);
            g.setColor(accent);
            g.fillRoundRect(x + size / 4, y + size / 2, size / 2, size / 3, 6, 6);
            if ("PLAYER".equals(type)) {
                g.setColor(GOLD_BRIGHT);
                g.drawLine(x + size / 2, y + size / 2, x + size * 3 / 4, y + size / 3);
            }
        }

        private void drawOverlay(Graphics2D g, String title, String subtitle, Color accent) {
            g.setColor(new Color(4, 8, 12, 205));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            int panelW = Math.min(440, getWidth() - 40);
            int panelH = 140;
            int x = (getWidth() - panelW) / 2;
            int y = (getHeight() - panelH) / 2;
            g.setColor(new Color(14, 22, 29, 245));
            g.fillRoundRect(x, y, panelW, panelH, 20, 20);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 185));
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(x, y, panelW, panelH, 20, 20);
            g.setFont(new Font("Georgia", Font.BOLD, 24));
            drawCentered(g, title, getWidth() / 2, y + 58);
            g.setColor(TEXT);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            drawCentered(g, subtitle, getWidth() / 2, y + 91);
        }

        private void drawCentered(Graphics2D g, String text, int centerX, int baseline) {
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
        }
    }

    private static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    private class BackdropPanel extends JPanel {
        private final Image image;
        private BackdropPanel(Image image) { this.image = image; setOpaque(true); }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            if (image != null) g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            g.setPaint(new GradientPaint(0, 0, new Color(5, 9, 14, 140), getWidth(), getHeight(), new Color(5, 9, 14, 230)));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(229, 186, 97, 20));
            for (int x = 0; x < getWidth(); x += 52) g.drawLine(x, 0, x - 300, getHeight());
            g.dispose();
        }
    }

    private static class RoundedPanel extends JPanel {
        private final Color fill;
        private final Color stroke;
        private final int radius;
        private RoundedPanel(Color fill, Color stroke, int radius) { this.fill = fill; this.stroke = stroke; this.radius = radius; setOpaque(false); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            g.setColor(new Color(0, 0, 0, 55));
            g.fillRoundRect(2, 3, getWidth() - 3, getHeight() - 3, radius, radius);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, radius, radius);
            g.setColor(stroke);
            g.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, radius, radius);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class ActionButton extends JButton {
        private final Color fill;
        private final Color foreground;
        private boolean hovered;
        private ActionButton(String title, String tooltip, Color fill, Color foreground, Runnable action) {
            super(title);
            this.fill = fill;
            this.foreground = foreground;
            setToolTipText(tooltip);
            setFont(new Font("Segoe UI", Font.BOLD, 10));
            setForeground(foreground);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 13, 9, 13));
            setContentAreaFilled(false);
            setFocusPainted(false);
            addActionListener(e -> action.run());
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            Color color = !isEnabled() ? new Color(45, 53, 58) : hovered ? fill.brighter() : fill;
            g.setColor(color);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
            if (hovered && isEnabled()) {
                g.setColor(new Color(255, 255, 255, 55));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 11, 11);
            }
            g.dispose();
            setForeground(isEnabled() ? foreground : new Color(115, 125, 130));
            super.paintComponent(graphics);
        }
    }

    private static class QuietButton extends JButton {
        private boolean hovered;
        private QuietButton(String title, Runnable action) {
            super(title);
            setFont(new Font("Segoe UI", Font.BOLD, 10));
            setForeground(new Color(203, 211, 211));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 12, 10, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            addActionListener(e -> action.run());
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            if (hovered) {
                g.setColor(new Color(255, 255, 255, 18));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class FactChip extends JPanel {
        private FactChip(String text) {
            setOpaque(false);
            setBorder(new EmptyBorder(5, 8, 5, 8));
            add(new JLabel(text) {{ setFont(new Font("Segoe UI", Font.BOLD, 9)); setForeground(new Color(220, 222, 215)); }});
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            quality(g);
            g.setColor(new Color(15, 23, 29, 195));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g.setColor(new Color(255, 255, 255, 35));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class KeyCap extends JLabel {
        private KeyCap(String key) {
            super(key, SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 10));
            setForeground(TEXT);
            setPreferredSize(new Dimension(25, 23));
            setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 50)));
            setOpaque(true);
            setBackground(PANEL_LIGHT);
        }
    }
}
