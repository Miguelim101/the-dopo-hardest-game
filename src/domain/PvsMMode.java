package domain;

import java.util.List;

public class PvsMMode implements GameMode {

    private final MachineProfile machineProfile;

    /**
     * @param machineProfile the AI strategy for the second player (index 1)
     */
    public PvsMMode(MachineProfile machineProfile) {
        this.machineProfile = machineProfile;
    }

    @Override
    public void processPlayerCollisions(List<Player> activePlayers, GameEngine engine) {
        // Players do not kill each other in PvsM; the machine is just another
        // controlled entity, not an enemy in the collision sense.
    }

    @Override
    public void applyMachineControl(List<Player> players,
                                    List<Enemy> enemies,
                                    List<InteractiveElement> elements,
                                    double deltaTime) {
        if (players.size() < 2) return;

        Player machinePlayer = players.get(1);
        if (!machinePlayer.isAlive()) return;

        List<Player> opponents = players.subList(0, 1);
        machineProfile.control(machinePlayer, opponents, enemies, elements, deltaTime);
    }

    public MachineProfile getMachineProfile() { return machineProfile; }
}