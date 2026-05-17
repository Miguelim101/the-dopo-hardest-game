package domain;

public interface SkinState {

    double getSpeedMultiplier();
    double getSizeMultiplier();
    String getSkinName();

    /**
     * Called when the player wearing this skin takes a hit.
     * Returns the next SkinState after absorbing the hit.
     */
    SkinState onHit(Player player);

    /**
     * Called every update tick. Allows timed skins to count down.
     * Returns the next SkinState (may be self).
     */
    SkinState tick(double deltaTime);
}