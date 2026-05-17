package domain;

public class LinearMovement implements EnemyMovementStrategy {

    public enum Axis { HORIZONTAL, VERTICAL }

    private final Axis axis;
    private final double speedMultiplier;
    private double direction;

    /**
     * @param axis            movement axis
     * @param speedMultiplier 1.0 for normal, 2.0 for type-A accelerated
     * @param initialDir      +1.0 or -1.0
     */
    public LinearMovement(Axis axis, double speedMultiplier, double initialDir) {
        this.axis            = axis;
        this.speedMultiplier = speedMultiplier;
        this.direction       = (initialDir >= 0) ? 1.0 : -1.0;
    }

    public LinearMovement(Axis axis) {
        this(axis, 1.0, 1.0);
    }

    @Override
    public void move(Enemy enemy, double deltaTime, double worldWidth, double worldHeight) {
        double speed = enemy.getBaseSpeed() * speedMultiplier;
        double size  = enemy.getSize();

        if (axis == Axis.HORIZONTAL) {
            double nx = enemy.getX() + direction * speed * deltaTime;
            if (nx < 0) {
                nx = 0;
                direction = 1.0;
            } else if (nx + size > worldWidth) {
                nx = worldWidth - size;
                direction = -1.0;
            }
            enemy.setX(nx);
        } else {
            double ny = enemy.getY() + direction * speed * deltaTime;
            if (ny < 0) {
                ny = 0;
                direction = 1.0;
            } else if (ny + size > worldHeight) {
                ny = worldHeight - size;
                direction = -1.0;
            }
            enemy.setY(ny);
        }
    }

    public double getSpeedMultiplier() { return speedMultiplier; }
    public Axis getAxis()              { return axis; }
}