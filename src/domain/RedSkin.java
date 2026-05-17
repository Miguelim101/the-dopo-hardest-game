package domain;

public class RedSkin implements SkinState {

    private static final double SPEED = 1.0;
    private static final double SIZE  = 1.0;

    @Override
    public double getSpeedMultiplier() { return SPEED; }

    @Override
    public double getSizeMultiplier() { return SIZE; }

    @Override
    public String getSkinName() { return "Blinky"; }

    @Override
    public SkinState onHit(Player player) {
        player.die();
        return this;
    }

    @Override
    public SkinState tick(double deltaTime) {
        return this;
    }
}