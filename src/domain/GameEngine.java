package domain;

import java.util.ArrayList;
import java.util.List;

public class GameEngine {

    private final List<Player> players = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<InteractiveElement> elements = new ArrayList<>();

    private int coinCount = 0;
    private int totalCoins = 0;
    private boolean victory = false;
    private boolean gameOver = false;

    private GameMode gameMode;

    private static final double WORLD_WIDTH = 800.0;
    private static final double WORLD_HEIGHT = 600.0;

    public GameEngine(GameMode gameMode) {
        this.gameMode = gameMode;
    }

    public void update(double deltaTime) {
        if (victory || gameOver) return;

        updatePlayers(deltaTime);
        updateEnemies(deltaTime);
        processCollisions();
        processMachineInput(deltaTime);
        checkGameOver();
    }

    private void updatePlayers(double deltaTime) {
        for (Player player : players) {
            player.update(deltaTime, WORLD_WIDTH, WORLD_HEIGHT);
        }
    }

    private void updateEnemies(double deltaTime) {
        for (Enemy enemy : enemies) {
            enemy.update(deltaTime, WORLD_WIDTH, WORLD_HEIGHT);
        }
    }

    private void processCollisions() {
        List<Player> activePlayers = getActivePlayers();

        for (Player player : activePlayers) {
            for (InteractiveElement element : new ArrayList<>(elements)) {
                if (element.isActive() && player.isAlive() &&
                        player.getBounds().overlaps(element.getBounds())) {
                    element.onOverlap(player, this);
                }
            }

            for (Enemy enemy : new ArrayList<>(enemies)) {
                if (enemy.isAlive() && player.isAlive() &&
                        player.getBounds().overlaps(enemy.getBounds())) {
                    player.die();
                }
            }
        }

        gameMode.processPlayerCollisions(activePlayers, this);
    }

    private void processMachineInput(double deltaTime) {
        gameMode.applyMachineControl(players, enemies, elements, deltaTime);
    }

    private void checkGameOver() {
        boolean allDead = players.stream().noneMatch(Player::isAlive);
        if (allDead) {
            gameOver = true;
        }
    }

    public void registerCoin() {
        coinCount++;
    }

    public boolean allCoinsCollected() {
        return coinCount >= totalCoins;
    }

    public void triggerVictory() {
        if (allCoinsCollected()) {
            victory = true;
        }
    }

    public void removeElement(InteractiveElement element) {
        element.deactivate();
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public void addInteractiveElement(InteractiveElement element) {
        elements.add(element);
        if (element.countsAsCoin()) {
            totalCoins++;
        }
    }

    public List<Player> getActivePlayers() {
        List<Player> active = new ArrayList<>();
        for (Player p : players) {
            if (p.isAlive()) active.add(p);
        }
        return active;
    }

    public List<Enemy> getEnemies() { return enemies; }
    public List<InteractiveElement> getElements() { return elements; }
    public List<Player> getPlayers() { return players; }

    public int getCoinCount() { return coinCount; }
    public int getTotalCoins() { return totalCoins; }
    public boolean isVictory() { return victory; }
    public boolean isGameOver() { return gameOver; }

    public double getWorldWidth() { return WORLD_WIDTH; }
    public double getWorldHeight() { return WORLD_HEIGHT; }
}