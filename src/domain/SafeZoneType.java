package domain;

public abstract class SafeZoneType {

    private SafeZoneType() {}

    public abstract void apply(Player player, GameEngine engine, SafeZone zone);

    // -------------------------------------------------------------------------
    // Singleton instances
    // -------------------------------------------------------------------------

    public static final SafeZoneType START = new SafeZoneType() {
        @Override
        public void apply(Player player, GameEngine engine, SafeZone zone) {
            // Starting zone: no special action beyond being a safe area.
        }

        @Override
        public String toString() { return "START"; }
    };

    public static final SafeZoneType CHECKPOINT = new SafeZoneType() {
        @Override
        public void apply(Player player, GameEngine engine, SafeZone zone) {
            player.setSpawn(zone.getBounds().getX(), zone.getBounds().getY());
        }

        @Override
        public String toString() { return "CHECKPOINT"; }
    };

    public static final SafeZoneType FINISH = new SafeZoneType() {
        @Override
        public void apply(Player player, GameEngine engine, SafeZone zone) {
            engine.triggerVictory();
        }

        @Override
        public String toString() { return "FINISH"; }
    };
}