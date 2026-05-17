package domain;

import java.util.List;
import java.util.Random;

public class RandomMachine implements MachineProfile {

    private static final double CHANGE_INTERVAL = 0.6;
    private static final double[] DIRS = { -1.0, 0.0, 1.0 };

    private final Random random;
    private double timer = 0.0;
    private double currentVx = 0.0;
    private double currentVy = 0.0;

    public RandomMachine() {
        this.random = new Random();
    }

    public RandomMachine(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public void control(Player machinePlayer,
                        List<Player> opponents,
                        List<Enemy> enemies,
                        List<InteractiveElement> elements,
                        double deltaTime) {
        timer -= deltaTime;
        if (timer <= 0) {
            currentVx = DIRS[random.nextInt(DIRS.length)];
            currentVy = DIRS[random.nextInt(DIRS.length)];
            timer = CHANGE_INTERVAL + random.nextDouble() * 0.4;
        }
        machinePlayer.setVelocity(currentVx, currentVy);
    }
}