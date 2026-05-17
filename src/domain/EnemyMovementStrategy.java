package domain;

public interface EnemyMovementStrategy {

    /**
     * Computes and applies the next position of the enemy.
     *
     * @param enemy       the enemy to move
     * @param deltaTime   time elapsed since last update (seconds)
     * @param worldWidth  horizontal world boundary
     * @param worldHeight vertical world boundary
     */
    void move(Enemy enemy, double deltaTime, double worldWidth, double worldHeight);
}