package domain;

public class YellowCoin implements InteractiveElement {

    private final Rectangle bounds;
    private boolean active;

    public YellowCoin(double x, double y) {
        this.bounds = new Rectangle(x, y, 12.0, 12.0);
        this.active = true;
    }

    @Override
    public void onOverlap(Player player, GameEngine engine) {
        engine.registerCoin();
        engine.removeElement(this);
    }

    @Override
    public Rectangle getBounds() { return bounds; }

    @Override
    public boolean isActive() { return active; }

    @Override
    public void deactivate() { active = false; }

    @Override
    public boolean countsAsCoin() { return true; }
}