package domain;

public class Bomb implements InteractiveElement {

    private final Rectangle bounds;
    private boolean active;

    public Bomb(double x, double y) {
        this.bounds = new Rectangle(x, y, 18.0, 18.0);
        this.active = true;
    }

    @Override
    public void onOverlap(Player player, GameEngine engine) {
        player.die();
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