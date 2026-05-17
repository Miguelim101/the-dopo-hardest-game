package domain;

public class Enemy {

    private static final double DEFAULT_SPEED = 100.0;
    private static final double DEFAULT_SIZE  = 24.0;

    private double x;
    private double y;
    private double baseSpeed;
    private double size;
    private boolean alive;

    private EnemyMovementStrategy strategy;

    public Enemy(double x, double y, EnemyMovementStrategy strategy) {
        this(x, y, DEFAULT_SPEED, DEFAULT_SIZE, strategy);
    }

    public Enemy(double x, double y, double baseSpeed, double size,
                 EnemyMovementStrategy strategy) {
        this.x         = x;
        this.y         = y;
        this.baseSpeed = baseSpeed;
        this.size      = size;
        this.strategy  = strategy;
        this.alive     = true;
    }

    public void update(double deltaTime, double worldWidth, double worldHeight) {
        if (!alive) return;
        strategy.move(this, deltaTime, worldWidth, worldHeight);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }

    public void eliminate() {
        alive = false;
    }

    public void setStrategy(EnemyMovementStrategy strategy) {
        this.strategy = strategy;
    }

    public double getX()          { return x; }
    public double getY()          { return y; }
    public double getBaseSpeed()  { return baseSpeed; }
    public double getSize()       { return size; }
    public boolean isAlive()      { return alive; }

    public void setX(double x)    { this.x = x; }
    public void setY(double y)    { this.y = y; }
}