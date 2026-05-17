package domain;

import java.util.List;

public interface GameMode {

    /**
     * Handles inter-player collisions (relevant in PvsP).
     */
    void processPlayerCollisions(List<Player> activePlayers, GameEngine engine);

    /**
     * Applies machine-controlled input for the second player when applicable.
     */
    void applyMachineControl(List<Player> players,
                             List<Enemy> enemies,
                             List<InteractiveElement> elements,
                             double deltaTime);
}