package domain;

import java.util.List;

public class PvsPMode implements GameMode {

    @Override
    public void processPlayerCollisions(List<Player> activePlayers, GameEngine engine) {
        if (activePlayers.size() < 2) return;

        for (int i = 0; i < activePlayers.size(); i++) {
            for (int j = i + 1; j < activePlayers.size(); j++) {
                Player a = activePlayers.get(i);
                Player b = activePlayers.get(j);
                if (a.isAlive() && b.isAlive() &&
                        a.getBounds().overlaps(b.getBounds())) {
                    a.die();
                    b.die();
                }
            }
        }
    }

    @Override
    public void applyMachineControl(List<Player> players,
                                    List<Enemy> enemies,
                                    List<InteractiveElement> elements,
                                    double deltaTime) {
        // Both players are human-controlled in PvsP.
    }
}