package domain;

public class HealthSource implements InteractiveElement {

    private final Rectangle bounds;
    private boolean active;

    public HealthSource(double x, double y) {
        this.bounds = new Rectangle(x, y, 16.0, 16.0);
        this.active = true;
    }

    @Override
    public void onOverlap(Player player, GameEngine engine) {
        player.addLife();
        engine.removeElement(this);
    }

    @Override
    public Rectangle getBounds() { return bounds; }

    @Override
    public boolean isActive() { return active; }

    @Override
    public void deactivate() { active = false; }

    @Override
    public boolean countsAsCoin() { return false; }
}