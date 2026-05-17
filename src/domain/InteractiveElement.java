package domain;

public interface InteractiveElement {

    /**
     * Double-dispatch collision handler. Called by GameEngine when a Player
     * overlaps this element.
     */
    void onOverlap(Player player, GameEngine engine);

    Rectangle getBounds();

    boolean isActive();

    void deactivate();

    /**
     * Returns true if this element should increment the total coin counter
     * when added to the engine.
     */
    boolean countsAsCoin();
}