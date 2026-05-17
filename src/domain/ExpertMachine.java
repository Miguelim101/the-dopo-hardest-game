package domain;

import java.util.List;

public class ExpertMachine implements MachineProfile {

    private static final double ENEMY_AVOIDANCE_RADIUS = 80.0;

    @Override
    public void control(Player machinePlayer,
                        List<Player> opponents,
                        List<Enemy> enemies,
                        List<InteractiveElement> elements,
                        double deltaTime) {

        double mx = machinePlayer.getX();
        double my = machinePlayer.getY();

        // Check if any enemy is dangerously close.
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive()) continue;
            double dx = enemy.getX() - mx;
            double dy = enemy.getY() - my;
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist < ENEMY_AVOIDANCE_RADIUS) {
                // Flee: move directly away from the enemy.
                machinePlayer.setVelocity(
                        dist == 0 ? -1 : -dx / dist,
                        dist == 0 ? -1 : -dy / dist
                );
                return;
            }
        }

        // Target the nearest YellowCoin.
        InteractiveElement target = findNearestCoin(mx, my, elements);
        if (target != null) {
            double tx = target.getBounds().getX();
            double ty = target.getBounds().getY();
            double dx  = tx - mx;
            double dy  = ty - my;
            double mag = Math.sqrt(dx * dx + dy * dy);
            if (mag < 1.0) {
                machinePlayer.setVelocity(0, 0);
            } else {
                machinePlayer.setVelocity(dx / mag, dy / mag);
            }
            return;
        }

        // No coins left — hold position.
        machinePlayer.setVelocity(0, 0);
    }

    private InteractiveElement findNearestCoin(double mx, double my,
                                               List<InteractiveElement> elements) {
        InteractiveElement nearest = null;
        double minDist = Double.MAX_VALUE;

        for (InteractiveElement el : elements) {
            if (!el.isActive() || !el.countsAsCoin()) continue;
            double ex = el.getBounds().getX();
            double ey = el.getBounds().getY();
            double d  = Math.sqrt((ex - mx) * (ex - mx) + (ey - my) * (ey - my));
            if (d < minDist) {
                minDist = d;
                nearest = el;
            }
        }
        return nearest;
    }
}