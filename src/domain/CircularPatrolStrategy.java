package domain;

public class CircularPatrolStrategy implements EnemyMovementStrategy {

    private final double centerX;
    private final double centerY;
    private final double radius;
    private final double angularSpeed;
    private double angle;

    /**
     * @param centerX      orbit center X
     * @param centerY      orbit center Y
     * @param radius       orbit radius in pixels
     * @param angularSpeed radians per second (negative = clockwise)
     * @param startAngle   initial angle in radians
     */
    public CircularPatrolStrategy(double centerX, double centerY,
                                  double radius, double angularSpeed,
                                  double startAngle) {
        this.centerX      = centerX;
        this.centerY      = centerY;
        this.radius       = radius;
        this.angularSpeed = angularSpeed;
        this.angle        = startAngle;
    }

    public CircularPatrolStrategy(double centerX, double centerY, double radius) {
        this(centerX, centerY, radius, Math.PI, 0.0);
    }

    @Override
    public void move(Enemy enemy, double deltaTime, double worldWidth, double worldHeight) {
        angle += angularSpeed * deltaTime;
        if (angle > 2 * Math.PI)  angle -= 2 * Math.PI;
        if (angle < -2 * Math.PI) angle += 2 * Math.PI;

        double nx = centerX + radius * Math.cos(angle) - enemy.getSize() / 2.0;
        double ny = centerY + radius * Math.sin(angle) - enemy.getSize() / 2.0;

        nx = Math.max(0, Math.min(worldWidth  - enemy.getSize(), nx));
        ny = Math.max(0, Math.min(worldHeight - enemy.getSize(), ny));

        enemy.setX(nx);
        enemy.setY(ny);
    }

    public double getAngle()        { return angle; }
    public double getCenterX()      { return centerX; }
    public double getCenterY()      { return centerY; }
    public double getRadius()       { return radius; }
    public double getAngularSpeed() { return angularSpeed; }
}