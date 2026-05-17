package domain;

public class Player {

    private static final double BASE_SPEED  = 150.0;
    private static final double BASE_SIZE   = 24.0;

    private final int id;
    private double x;
    private double y;
    private double spawnX;
    private double spawnY;

    private double velocityX = 0.0;
    private double velocityY = 0.0;

    private int lives;
    private boolean alive;

    private SkinState skinState;

    public Player(int id, double x, double y, SkinState initialSkin, int lives) {
        this.id        = id;
        this.x         = x;
        this.y         = y;
        this.spawnX    = x;
        this.spawnY    = y;
        this.skinState = initialSkin;
        this.lives     = lives;
        this.alive     = true;
    }

    public void update(double deltaTime, double worldWidth, double worldHeight) {
        if (!alive) return;

        skinState = skinState.tick(deltaTime);

        double speed = BASE_SPEED * skinState.getSpeedMultiplier();
        x += velocityX * speed * deltaTime;
        y += velocityY * speed * deltaTime;

        double size = BASE_SIZE * skinState.getSizeMultiplier();
        x = Math.max(0, Math.min(worldWidth  - size, x));
        y = Math.max(0, Math.min(worldHeight - size, y));
    }

    public Rectangle getBounds() {
        double size = BASE_SIZE * skinState.getSizeMultiplier();
        return new Rectangle(x, y, size, size);
    }

    public void die() {
        lives--;
        if (lives <= 0) {
            alive = false;
        } else {
            respawn();
        }
    }

    public void respawn() {
        x = spawnX;
        y = spawnY;
        velocityX = 0;
        velocityY = 0;
    }

    public void setSpawn(double sx, double sy) {
        this.spawnX = sx;
        this.spawnY = sy;
    }

    public void setVelocity(double vx, double vy) {
        this.velocityX = vx;
        this.velocityY = vy;
    }

    public void setSkinState(SkinState skin) {
        this.skinState = skin;
    }

    public void addLife() {
        lives++;
        if (!alive && lives > 0) {
            alive = true;
            respawn();
        }
    }

    public void hit() {
        skinState = skinState.onHit(this);
    }

    public int getId()             { return id; }
    public double getX()           { return x; }
    public double getY()           { return y; }
    public double getSpawnX()      { return spawnX; }
    public double getSpawnY()      { return spawnY; }
    public int getLives()          { return lives; }
    public boolean isAlive()       { return alive; }
    public SkinState getSkinState(){ return skinState; }
    public double getVelocityX()   { return velocityX; }
    public double getVelocityY()   { return velocityY; }
}