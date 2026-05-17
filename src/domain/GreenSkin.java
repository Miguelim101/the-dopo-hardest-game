package domain;

public class GreenSkin implements SkinState {

    private static final double SPEED_NORMAL   = 1.0;
    private static final double SPEED_DAMAGED  = 0.7;
    private static final double SIZE           = 1.0;

    private final boolean damaged;

    public GreenSkin() {
        this.damaged = false;
    }

    private GreenSkin(boolean damaged) {
        this.damaged = damaged;
    }

    @Override
    public double getSpeedMultiplier() {
        return damaged ? SPEED_DAMAGED : SPEED_NORMAL;
    }

    @Override
    public double getSizeMultiplier() { return SIZE; }

    @Override
    public String getSkinName() { return damaged ? "Clyde (Damaged)" : "Clyde"; }

    @Override
    public SkinState onHit(Player player) {
        if (damaged) {
            player.die();
            return this;
        }
        return new GreenSkin(true);
    }

    @Override
    public SkinState tick(double deltaTime) {
        return this;
    }

    public boolean isDamaged() { return damaged; }
}