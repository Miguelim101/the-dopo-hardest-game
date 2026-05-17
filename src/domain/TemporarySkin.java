package domain;

public class TemporarySkin implements SkinState {

    private final SkinState wrapped;
    private final SkinState previous;
    private double remaining;

    public TemporarySkin(SkinState wrapped, SkinState previous, double durationSeconds) {
        this.wrapped   = wrapped;
        this.previous  = previous;
        this.remaining = durationSeconds;
    }

    @Override
    public double getSpeedMultiplier() { return wrapped.getSpeedMultiplier(); }

    @Override
    public double getSizeMultiplier() { return wrapped.getSizeMultiplier(); }

    @Override
    public String getSkinName() { return wrapped.getSkinName() + " (Temp)"; }

    @Override
    public SkinState onHit(Player player) {
        return wrapped.onHit(player);
    }

    @Override
    public SkinState tick(double deltaTime) {
        remaining -= deltaTime;
        if (remaining <= 0) {
            return previous;
        }
        return this;
    }

    public double getRemaining() { return remaining; }
}