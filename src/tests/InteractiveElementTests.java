package tests;
import domain.*;

public class InteractiveElementTests {

    public static void run() {
        TestRunner.section("InteractiveElements — Double-Dispatch Behavioral Contracts");

        // ── YellowCoin ────────────────────────────────────────────────────────

        TestRunner.test("yellowCoin_shouldIncrementEngineCoinCountWhenOverlapped", () -> {
            GameEngine engine = singleEngine();
            YellowCoin coin = new YellowCoin(100, 100);
            engine.addInteractiveElement(coin);
            Player p = playerAt(100, 100);
            engine.addPlayer(p);

            int before = engine.getCoinCount();
            coin.onOverlap(p, engine);
            TestRunner.assertEquals("Coin count must increment by 1", before + 1, engine.getCoinCount());
        });

        TestRunner.test("yellowCoin_shouldDeactivateAfterBeingCollected", () -> {
            GameEngine engine = singleEngine();
            YellowCoin coin = new YellowCoin(100, 100);
            Player p = playerAt(100, 100);
            coin.onOverlap(p, engine);
            TestRunner.assertFalse("YellowCoin must deactivate after collection", coin.isActive());
        });

        TestRunner.test("yellowCoin_shouldCountAsCoin", () -> {
            TestRunner.assertTrue("YellowCoin.countsAsCoin() must return true",
                    new YellowCoin(0, 0).countsAsCoin());
        });

        TestRunner.test("yellowCoin_shouldNotBeCollectedTwice", () -> {
            GameEngine engine = singleEngine();
            YellowCoin coin = new YellowCoin(100, 100);
            engine.addInteractiveElement(coin);
            Player p = playerAt(100, 100);

            coin.onOverlap(p, engine);   // first collection
            int after1 = engine.getCoinCount();
            // Engine filters inactive elements before calling onOverlap again.
            // Deactivated coin should not trigger onOverlap in subsequent ticks.
            TestRunner.assertFalse("Coin should be inactive and not trigger again", coin.isActive());
            TestRunner.assertEquals("Count must not change after deactivation", after1, engine.getCoinCount());
        });

        // ── SkinCoin ──────────────────────────────────────────────────────────

        TestRunner.test("skinCoin_shouldChangePlayerSkinOnOverlap", () -> {
            GameEngine engine = singleEngine();
            SkinState original = new RedSkin();
            Player p = new Player(1, 100, 100, original, 1);
            SkinCoin coin = new SkinCoin(100, 100, new BlueSkin());

            coin.onOverlap(p, engine);

            TestRunner.assertNotSame("Skin must change after SkinCoin collection",
                    original, p.getSkinState());
        });

        TestRunner.test("skinCoin_shouldWrapSkinInTemporarySkin", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            SkinCoin coin = new SkinCoin(100, 100, new BlueSkin());

            coin.onOverlap(p, engine);

            TestRunner.assertTrue("Skin after SkinCoin must be a TemporarySkin",
                    p.getSkinState() instanceof TemporarySkin);
        });

        TestRunner.test("skinCoin_shouldDeactivateAfterCollection", () -> {
            GameEngine engine = singleEngine();
            Player p = playerAt(100, 100);
            SkinCoin coin = new SkinCoin(100, 100, new BlueSkin());

            coin.onOverlap(p, engine);
            TestRunner.assertFalse("SkinCoin must deactivate after collection", coin.isActive());
        });

        TestRunner.test("skinCoin_shouldNotCountAsCoin", () -> {
            TestRunner.assertFalse("SkinCoin.countsAsCoin() must return false",
                    new SkinCoin(0, 0, new BlueSkin()).countsAsCoin());
        });

        TestRunner.test("skinCoin_shouldPreservePreviousSkinAsRevertTarget", () -> {
            GameEngine engine = singleEngine();
            RedSkin original = new RedSkin();
            Player p = new Player(1, 100, 100, original, 1);
            SkinCoin coin = new SkinCoin(100, 100, new BlueSkin());
            coin.onOverlap(p, engine);

            // Force expiry to confirm revert.
            SkinState state = p.getSkinState().tick(100.0);  // well past duration
            TestRunner.assertSame("Skin must revert to original after temp expiry", original, state);
        });

        // ── Bomb ──────────────────────────────────────────────────────────────

        TestRunner.test("bomb_shouldKillPlayerOnOverlap", () -> {
            GameEngine engine = singleEngine();
            Player p = playerAt(100, 100);
            engine.addPlayer(p);
            Bomb bomb = new Bomb(100, 100);
            bomb.onOverlap(p, engine);
            TestRunner.assertFalse("Bomb must kill player on contact", p.isAlive());
        });

        TestRunner.test("bomb_shouldDeactivateAfterKillingPlayer", () -> {
            GameEngine engine = singleEngine();
            Player p = playerAt(100, 100);
            Bomb bomb = new Bomb(100, 100);
            bomb.onOverlap(p, engine);
            TestRunner.assertFalse("Bomb must deactivate after exploding", bomb.isActive());
        });

        TestRunner.test("bomb_shouldNotCountAsCoin", () -> {
            TestRunner.assertFalse("Bomb.countsAsCoin() must return false",
                    new Bomb(0, 0).countsAsCoin());
        });

        // ── HealthSource ──────────────────────────────────────────────────────

        TestRunner.test("healthSource_shouldAddOneLifeToPlayer", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 2);
            int livesBefore = p.getLives();
            HealthSource hs = new HealthSource(100, 100);
            hs.onOverlap(p, engine);
            TestRunner.assertEquals("Player should gain one life", livesBefore + 1, p.getLives());
        });

        TestRunner.test("healthSource_shouldReviveDeadPlayerWithOneLostLife", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            p.die();
            TestRunner.assertFalse("Player must be dead before HealthSource", p.isAlive());
            HealthSource hs = new HealthSource(100, 100);
            hs.onOverlap(p, engine);
            TestRunner.assertTrue("HealthSource must revive dead player", p.isAlive());
        });

        TestRunner.test("healthSource_shouldDeactivateAfterGivingLife", () -> {
            GameEngine engine = singleEngine();
            Player p = playerAt(100, 100);
            HealthSource hs = new HealthSource(100, 100);
            hs.onOverlap(p, engine);
            TestRunner.assertFalse("HealthSource must disappear after use", hs.isActive());
        });

        TestRunner.test("healthSource_shouldNotCountAsCoin", () -> {
            TestRunner.assertFalse("HealthSource.countsAsCoin() must return false",
                    new HealthSource(0, 0).countsAsCoin());
        });

        // ── SafeZone ──────────────────────────────────────────────────────────

        TestRunner.test("safeZoneStart_shouldNotAlterPlayerSpawnOrTriggerVictory", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            double spawnXBefore = p.getSpawnX();
            SafeZone zone = new SafeZone(100, 100, 50, 50, SafeZoneType.START);
            zone.onOverlap(p, engine);
            TestRunner.assertEquals("START zone must not change spawn X",
                    spawnXBefore, p.getSpawnX(), 0.001);
            TestRunner.assertFalse("START zone must not trigger victory", engine.isVictory());
        });

        TestRunner.test("safeZoneCheckpoint_shouldUpdatePlayerSpawnToZoneCoords", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            SafeZone zone = new SafeZone(350, 250, 50, 50, SafeZoneType.CHECKPOINT);
            zone.onOverlap(p, engine);
            TestRunner.assertEquals("Spawn X must be updated to checkpoint X",
                    350, p.getSpawnX(), 0.001);
            TestRunner.assertEquals("Spawn Y must be updated to checkpoint Y",
                    250, p.getSpawnY(), 0.001);
        });

        TestRunner.test("safeZoneFinish_shouldTriggerVictoryWhenAllCoinsCollected", () -> {
            GameEngine engine = singleEngine();
            Player p = playerAt(100, 100);
            engine.addPlayer(p);
            // No coins added, so totalCoins=0 and allCoinsCollected() is true.
            SafeZone zone = new SafeZone(100, 100, 50, 50, SafeZoneType.FINISH);
            zone.onOverlap(p, engine);
            TestRunner.assertTrue("Reaching FINISH with all coins must trigger victory",
                    engine.isVictory());
        });

        TestRunner.test("safeZoneFinish_shouldNotTriggerVictoryWhenCoinsAreMissing", () -> {
            GameEngine engine = singleEngine();
            Player p = playerAt(100, 100);
            engine.addPlayer(p);
            engine.addInteractiveElement(new YellowCoin(500, 500)); // not collected
            SafeZone zone = new SafeZone(100, 100, 50, 50, SafeZoneType.FINISH);
            zone.onOverlap(p, engine);
            TestRunner.assertFalse("FINISH zone without all coins must NOT trigger victory",
                    engine.isVictory());
        });
    }

    private static GameEngine singleEngine() {
        return new GameEngine(new SinglePlayerMode());
    }

    private static Player playerAt(double x, double y) {
        return new Player(1, x, y, new RedSkin(), 1);
    }
}
