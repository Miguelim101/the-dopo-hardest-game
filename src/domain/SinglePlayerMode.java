package domain;

import java.util.List;

public class SinglePlayerMode implements GameMode {

    @Override
    public void processPlayerCollisions(List<Player> activePlayers, GameEngine engine) {
        // No inter-player collisions in single-player mode.
    }

    @Override
    public void applyMachineControl(List<Player> players,
                                    List<Enemy> enemies,
                                    List<InteractiveElement> elements,
                                    double deltaTime) {
        // No machine control in single-player mode.
    }
}