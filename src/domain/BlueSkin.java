package domain;

public class BlueSkin implements SkinState {

    private static final double SPEED = 1.5;
    private static final double SIZE  = 1.5;

    @Override
    public double getSpeedMultiplier() { return SPEED; }

    @Override
    public double getSizeMultiplier() { return SIZE; }

    @Override
    public String getSkinName() { return "Inky"; }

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