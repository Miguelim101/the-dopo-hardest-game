package domain;

import java.util.List;

public interface MachineProfile {

    /**
     * Computes and applies velocity to the machine-controlled player.
     *
     * @param machinePlayer the player under machine control
     * @param opponents     human player(s) to react to
     * @param enemies       enemy list for obstacle avoidance
     * @param elements      interactive elements (coins, hazards, etc.)
     * @param deltaTime     elapsed time in seconds
     */
    void control(Player machinePlayer,
                 List<Player> opponents,
                 List<Enemy> enemies,
                 List<InteractiveElement> elements,
                 double deltaTime);
}