package domain;

public class SafeZone implements InteractiveElement {

    private final Rectangle bounds;
    private final SafeZoneType type;
    private boolean active;

    public SafeZone(double x, double y, double width, double height, SafeZoneType type) {
        this.bounds = new Rectangle(x, y, width, height);
        this.type   = type;
        this.active = true;
    }

    @Override
    public void onOverlap(Player player, GameEngine engine) {
        type.apply(player, engine, this);
    }

    @Override
    public Rectangle getBounds() { return bounds; }

    @Override
    public boolean isActive() { return active; }

    @Override
    public void deactivate() { active = false; }

    @Override
    public boolean countsAsCoin() { return false; }

    public SafeZoneType getType() { return type; }
}