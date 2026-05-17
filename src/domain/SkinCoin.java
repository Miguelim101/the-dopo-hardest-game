package domain;

public class SkinCoin implements InteractiveElement {

    private static final double DURATION = 8.0;

    private final Rectangle bounds;
    private final SkinState grantedSkin;
    private boolean active;

    public SkinCoin(double x, double y, SkinState grantedSkin) {
        this.bounds      = new Rectangle(x, y, 14.0, 14.0);
        this.grantedSkin = grantedSkin;
        this.active      = true;
    }

    @Override
    public void onOverlap(Player player, GameEngine engine) {
        SkinState previous = player.getSkinState();
        player.setSkinState(new TemporarySkin(grantedSkin, previous, DURATION));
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