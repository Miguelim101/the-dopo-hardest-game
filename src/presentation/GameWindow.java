package presentation;

import domain.Action;
import domain.GameEngine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Main window frame. Contains the canvas renderer and captures operating system input events.
 */
public class GameWindow extends JFrame {

  /*  private final GameEngine engine;
    private final GameCanvas canvas;
    private Timer gameLoop; // Swing Timer to drive updates at ~60 FPS

    public GameWindow(GameEngine engine) {
        this.engine = engine;
        this.canvas = new GameCanvas();

        setupWindow();
        setupInputHandlers();
        startGameLoop();
    }

    private void setupWindow() {
        setTitle("The DOPO Hardest Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(canvas);
        pack();
        setLocationRelativeTo(null); // Center window on screen
    }

    private void setupInputHandlers() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // Physical to logical mapping example for Player 1 (ID 1)
                int playerId = 1;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W -> engine.processPlayerInput(playerId, Action.UP);
                    case KeyEvent.VK_S -> engine.processPlayerInput(playerId, Action.DOWN);
                    case KeyEvent.VK_A -> engine.processPlayerInput(playerId, Action.LEFT);
                    case KeyEvent.VK_D -> engine.processPlayerInput(playerId, Action.RIGHT);
                    case KeyEvent.VK_P -> engine.togglePause();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int playerId = 1;
                // Halt movement vector tracking when directional keys are released
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W, KeyEvent.VK_S, KeyEvent.VK_A, KeyEvent.VK_D ->
                            engine.processPlayerInput(playerId, Action.STOP);
                }
            }
        });
    }

    private void startGameLoop() {
        // ~60 frames per second (1000ms / 60 ≈ 16ms)
        gameLoop = new Timer(16, e -> {
            engine.update(); // 1. Drive domain mathematical calculations
            canvas.repaint(); // 2. Trigger asynchronous graphic rendering pass
        });
        gameLoop.start();
    }
    */
    /**
     * Inner custom panel dedicated to pure screen painting operations (Leverages Swing Double Buffering).
     */
    /*
    private class GameCanvas extends JPanel {

        public GameCanvas() {
            setPreferredSize(new Dimension(800, 600)); // Standardized board boundary dimensions
            setBackground(new Color(200, 200, 255)); // Classic The World's Hardest Game background blue
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 1. Draw Heads-Up Display (Deaths, Coins, Remaining Time)
            drawHUD(g2d);

            // 2. Draw Interactive Elements (Coins, safe zones, etc.)
            // for (var element : engine.getInteractiveElements()) { ... }

            // 3. Draw Enemies
            // for (var enemy : engine.getEnemies()) { ... }

            // 4. Draw Players
            // for (var player : engine.getPlayers()) { ... }
        }

        private void drawHUD(Graphics2D g2d) {
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));

            String hudText = String.format("DEATHS: %d  |  COINS LEFT: %d  |  TIME: %ds",
                    engine.getDeaths(), engine.getRemainingCoins(), engine.getRemainingTimeSeconds());

            g2d.drawString(hudText, 20, 30);

            if (engine.isPaused()) {
                g2d.drawString("PAUSED", getWidth() / 2 - 30, getHeight() / 2);
            }
        }
    }
    */
}