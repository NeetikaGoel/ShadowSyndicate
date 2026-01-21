package gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import game.*;
import enums.*;
import world.*;
import entities.*;
import java.util.HashMap;
import java.util.Map;

public class GameWindow extends JFrame {
    private GameStateManager manager;
    private JPanel cards;
    private CardLayout cardLayout;
    private Map<CellType, Image> imageCache = new HashMap<>();
    private Image goldBarIcon, heartRed, heartGray, lockIcon, unlockIcon;
    private Image backgroundImage; 
    private int unlockedLevels = 1;
    private String overlayMessage = null;
    private boolean missionPassed = false;

    private final String MAIN_FONT = "Georgia";

    public GameWindow(GameStateManager manager) {
        this.manager = manager;
        loadAssets();
        setTitle("SHADOW SYNDICATE: LEDGER OF GOLD");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Dynamic scaling: Try to take up most of the screen but fit the grid
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle bounds = ge.getMaximumWindowBounds();
        setSize(1300, Math.min(950, bounds.height)); 
        
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.BLACK);
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(Color.BLACK);
        showMainMenu();
        add(cards);
        setVisible(true);
    }

    private void loadAssets() {
        try {
            String path = "src/main/java/images/";
            backgroundImage = new ImageIcon(path + "bg1.jpg").getImage();
            
            imageCache.put(CellType.PLAYER, new ImageIcon(path + "ninja.png").getImage());
            imageCache.put(CellType.GUARD, new ImageIcon(path + "prison-guard.png").getImage());
            imageCache.put(CellType.THIEF, new ImageIcon(path + "robber.png").getImage());
            imageCache.put(CellType.GOLD, new ImageIcon(path + "gold-bars.png").getImage());
            imageCache.put(CellType.EXIT, new ImageIcon(path + "exit.png").getImage());
            imageCache.put(CellType.WALL, new ImageIcon(path + "brick-wall.png").getImage());
            imageCache.put(CellType.EMPTY, new ImageIcon(path + "floor.png").getImage()); 
            
            goldBarIcon = new ImageIcon(path + "gold-bars.png").getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
            lockIcon = new ImageIcon(path + "lock.png").getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            unlockIcon = new ImageIcon(path + "unlocked.png").getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            heartRed = createHeartImage(new Color(255, 50, 50));
            heartGray = createHeartImage(new Color(60, 60, 60));
        } catch (Exception e) { System.err.println("Resource error: " + e.getMessage()); }
    }

    private Image createHeartImage(Color color) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(40, 40, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        g.setFont(new Font("Serif", Font.BOLD, 30));
        g.drawString("❤", 5, 30);
        g.dispose();
        return img;
    }

    private void showMainMenu() {
        overlayMessage = null;
        missionPassed = false;
        
        JPanel menuPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(50, 0, 30, 0));

        JLabel titleTop = new JLabel("SHADOW SYNDICATE", SwingConstants.CENTER);
        titleTop.setFont(new Font(MAIN_FONT, Font.BOLD, 70));
        titleTop.setForeground(Color.WHITE); 
        
        JLabel titleSub = new JLabel("LEDGER OF GOLD", SwingConstants.CENTER);
        titleSub.setFont(new Font(MAIN_FONT, Font.BOLD, 50)); 
        titleSub.setForeground(new Color(255, 215, 0)); 
        
        header.add(titleTop);
        header.add(titleSub);
        menuPanel.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        content.add(createStyledBox("HOW TO PLAY", createInstructionContent(), Color.GRAY), gbc);
        content.add(createStyledBox("SELECT LEVEL", createLevelButtons(), new Color(255, 215, 0)), gbc);

        menuPanel.add(content, BorderLayout.CENTER);
        cards.add(menuPanel, "MENU");
        cardLayout.show(cards, "MENU");
    }

    private JPanel createStyledBox(String title, Component innerContent, Color borderColor) {
        JPanel box = new JPanel(new BorderLayout());
        box.setPreferredSize(new Dimension(500, 400));
        box.setBackground(new Color(15, 15, 15, 220)); 
        box.setBorder(new LineBorder(borderColor, 2));
        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(new Font(MAIN_FONT, Font.BOLD, 24));
        lbl.setForeground(Color.WHITE);
        lbl.setBorder(new EmptyBorder(15, 0, 15, 0));
        box.add(lbl, BorderLayout.NORTH);
        box.add(innerContent, BorderLayout.CENTER);
        return box;
    }

    private JTextArea createInstructionContent() {
        JTextArea area = new JTextArea(
            "Move: Use Arrow Keys to move.\n\n" +
            "Objective: Collect 80% of gold to unlock the Exit.\n\n" +
            "Combat: Bump into enemies to fight. Success requires a weapon.\n\n" +
            "Stealth: Avoid the colored vision cones (Red=Guard, Yellow=Thief).\n\n" +
            "Durability: Watch your weapon bar! It breaks with use."
        );
        area.setFont(new Font(MAIN_FONT, Font.PLAIN, 18));
        area.setForeground(new Color(220, 220, 220));
        area.setOpaque(false);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(30, 30, 30, 30));
        return area;
    }

    private JPanel createLevelButtons() {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 15));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 50, 20, 50));
        for (int i = 1; i <= 3; i++) {
            final int id = i;
            boolean isLocked = i > unlockedLevels;
            JButton btn = new JButton(" LEVEL 0" + i);
            btn.setFont(new Font(MAIN_FONT, Font.BOLD, 28));
            btn.setIcon(new ImageIcon(isLocked ? lockIcon : unlockIcon));
            btn.setBackground(isLocked ? new Color(30, 30, 30) : new Color(60, 0, 0));
            btn.setForeground(isLocked ? Color.DARK_GRAY : Color.WHITE);
            btn.setEnabled(!isLocked);
            if (!isLocked) btn.addActionListener(e -> startLevel(id));
            p.add(btn);
        }
        return p;
    }

    private void startLevel(int levelId) {
        GameState state = GameInitializer.initializeGame(levelId);
        this.manager = new GameStateManager(state);
        overlayMessage = null;
        missionPassed = false;

        JPanel gameView = new JPanel(new BorderLayout());
        gameView.setBackground(Color.BLACK);

        JPanel topHud = new JPanel(new BorderLayout());
        topHud.setBackground(new Color(10, 10, 10));
        topHud.setPreferredSize(new Dimension(0, 80));
        topHud.setBorder(new MatteBorder(0, 0, 2, 0, Color.DARK_GRAY));

        JLabel nameLbl = new JLabel("    LEVEL " + levelId, SwingConstants.LEFT);
        nameLbl.setFont(new Font(MAIN_FONT, Font.BOLD, 30));
        nameLbl.setForeground(new Color(255, 240, 150)); 

        JPanel hudStats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 15));
        hudStats.setOpaque(false);

        // Dynamic Gold Goal Display
        int goal = (int)(state.getInitialLevelGold() * 0.8);
        JLabel goldLabel = new JLabel("GOLD: 0 / " + goal, new ImageIcon(goldBarIcon), JLabel.LEFT);
        goldLabel.setForeground(new Color(255, 255, 180));
        goldLabel.setFont(new Font(MAIN_FONT, Font.BOLD, 26));

        JProgressBar weaponBar = new JProgressBar(0, 100);
        int currentEff = state.getPlayer().getWeapon() != null ? state.getPlayer().getWeapon().getEffectiveness() : 0;
        weaponBar.setValue(currentEff);
        weaponBar.setStringPainted(true);
        weaponBar.setForeground(Color.GREEN);
        weaponBar.setBackground(Color.BLACK);
        weaponBar.setPreferredSize(new Dimension(150, 25));

        JPanel hearts = new JPanel();
        hearts.setOpaque(false);
        updateHearts(hearts, state.getPlayer().getLives());

        hudStats.add(new JLabel("WEAPON:", JLabel.RIGHT) {{ setForeground(Color.WHITE); }});
        hudStats.add(weaponBar);
        hudStats.add(goldLabel);
        hudStats.add(hearts);

        topHud.add(nameLbl, BorderLayout.WEST);
        topHud.add(hudStats, BorderLayout.EAST);

        GamePanel gridPanel = new GamePanel();
        gridPanel.updatePanelSize(); 

        JPanel centerWrapper = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        centerWrapper.add(gridPanel);

        // No scrollbar - fit to screen logic in GamePanel
        gameView.add(topHud, BorderLayout.NORTH);
        gameView.add(centerWrapper, BorderLayout.CENTER);

        cards.add(gameView, "GAME");
        cardLayout.show(cards, "GAME");

        this.setFocusable(true);
        this.requestFocusInWindow();

        for(KeyListener kl : getKeyListeners()) removeKeyListener(kl);
        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (overlayMessage != null || missionPassed) { showMainMenu(); return; }
                
                int k = e.getKeyCode();
                Direction dir = null;
                if (k == KeyEvent.VK_UP) dir = Direction.UP;
                else if (k == KeyEvent.VK_DOWN) dir = Direction.DOWN;
                else if (k == KeyEvent.VK_LEFT) dir = Direction.LEFT;
                else if (k == KeyEvent.VK_RIGHT) dir = Direction.RIGHT;

                if (dir != null) {
                    GameState st = manager.getState();
                    ActionResult res = manager.movePlayer(dir);

                    // Update UI
                    int currentGold = st.getPlayer().getGold();
                    goldLabel.setText("GOLD: " + currentGold + " / " + goal);
                    updateHearts(hearts, st.getPlayer().getLives());
                    
                    Weapon w = st.getPlayer().getWeapon();
                    if (w != null) {
                        weaponBar.setValue(w.getEffectiveness());
                        if (w.getEffectiveness() < 30) weaponBar.setForeground(Color.RED);
                    } else {
                        weaponBar.setValue(0);
                    }

                    if (st.isGameOver()) {
                        if (res.isSuccess() && res.getMessage().contains("ACCOMPLISHED")) {
                            missionPassed = true;
                            unlockedLevels = Math.min(3, unlockedLevels + 1);
                        } else {
                            overlayMessage = res.getMessage();
                        }
                    }
                    repaint();
                }
            }
        });
    }

    private void updateHearts(JPanel p, int lives) {
        p.removeAll();
        for (int i = 1; i <= 3; i++) p.add(new JLabel(new ImageIcon(i <= lives ? heartRed : heartGray)));
        p.revalidate();
    }

    private class GamePanel extends JPanel {
        // Dynamic Tile Scaling to fit exactly on screen without scrolling
        private int getTileSize() {
            Grid grid = manager.getState().getGrid();
            int availableHeight = GameWindow.this.getHeight() - 150; // Hud + Padding
            int availableWidth = GameWindow.this.getWidth() - 100;
            
            int sizeByHeight = availableHeight / grid.getRows();
            int sizeByWidth = availableWidth / grid.getCols();
            
            return Math.min(sizeByHeight, sizeByWidth);
        }

        public GamePanel() {
            setOpaque(false);
        }

        public void updatePanelSize() {
            Grid grid = manager.getState().getGrid();
            int tileSize = getTileSize();
            Dimension d = new Dimension(grid.getCols() * tileSize, grid.getRows() * tileSize);
            setPreferredSize(d);
            revalidate(); 
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            
            Grid grid = manager.getState().getGrid();
            int TILE = getTileSize();
            
            for (int r = 0; r < grid.getRows(); r++) {
                for (int c = 0; c < grid.getCols(); c++) {
                    CellType t = grid.getCell(r, c).getType();
                    Image img = imageCache.get(t);
                    if(img != null) g2.drawImage(img, c * TILE, r * TILE, TILE, TILE, null);
                }
            }
            
            // Vision zones
            for (Guard g_obj : manager.getState().getGuards()) {
                if (g_obj.isAlive()) {
                    g2.setColor(new Color(220, 50, 50, 80)); 
                    renderLoS(g2, g_obj.getRow(), g_obj.getCol(), g_obj.getVisionRange(), g_obj.getDirection(), TILE);
                }
            }
            for (Thief t_obj : manager.getState().getThieves()) {
                if (t_obj.isAlive()) {
                    g2.setColor(new Color(255, 255, 100, 80)); 
                    renderLoS(g2, t_obj.getRow(), t_obj.getCol(), t_obj.getVisionRange(), t_obj.getDirection(), TILE);
                }
            }
            
            // Entities
            Player p = manager.getState().getPlayer();
            g2.drawImage(imageCache.get(CellType.PLAYER), p.getX() * TILE, p.getY() * TILE, TILE, TILE, null);
            
            for (Guard g_obj : manager.getState().getGuards()) {
                if (g_obj.isAlive()) g2.drawImage(imageCache.get(CellType.GUARD), g_obj.getCol() * TILE, g_obj.getRow() * TILE, TILE, TILE, null);
            }
            for (Thief t_obj : manager.getState().getThieves()) {
                if (t_obj.isAlive()) g2.drawImage(imageCache.get(CellType.THIEF), t_obj.getCol() * TILE, t_obj.getRow() * TILE, TILE, TILE, null);
            }
            
            if (missionPassed) drawOverlay(g2, "MISSION ACCOMPLISHED", Color.GREEN, "Press any key to continue...");
            else if (overlayMessage != null) drawOverlay(g2, "MISSION FAILED", new Color(220, 50, 50), overlayMessage);
        }

        private void drawOverlay(Graphics2D g2, String title, Color color, String sub) {
            g2.setColor(new Color(0, 0, 0, 220));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(color);
            g2.setFont(new Font(MAIN_FONT, Font.BOLD, 45));
            g2.drawString(title, 20, getHeight()/2 - 20);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(MAIN_FONT, Font.PLAIN, 22));
            g2.drawString(sub, 20, getHeight()/2 + 30);
        }

        private void renderLoS(Graphics2D g2, int r, int c, int range, Direction dir, int TILE) {
            int dy = (dir == Direction.UP ? -1 : (dir == Direction.DOWN ? 1 : 0));
            int dx = (dir == Direction.LEFT ? -1 : (dir == Direction.RIGHT ? 1 : 0));
            int cr = r, cc = c;
            for (int i = 0; i < range; i++) {
                cr += dy; cc += dx;
                if (!manager.getState().getGrid().isInside(cr, cc)) break;
                if (manager.getState().getGrid().getCell(cr, cc).getType() == CellType.WALL) break;
                g2.fillRect(cc * TILE, cr * TILE, TILE, TILE);
            }
        }
    }
}