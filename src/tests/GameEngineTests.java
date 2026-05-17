package tests;
import domain.*;

public class GameEngineTests {

    private static final double DT = 0.016;

    public static void run() {
        TestRunner.section("GameEngine — Integration & State Machine Integrity");

        // ── Coin tracking ─────────────────────────────────────────────────────

        TestRunner.test("shouldTrackTotalCoinsAddedViaAddInteractiveElement", () -> {
            GameEngine engine = singleEngine();
            engine.addInteractiveElement(new YellowCoin(100, 100));
            engine.addInteractiveElement(new YellowCoin(200, 200));
            engine.addInteractiveElement(new YellowCoin(300, 300));
            TestRunner.assertEquals("Total coins must equal number of YellowCoins added",
                    3, engine.getTotalCoins());
        });

        TestRunner.test("shouldNotCountSkinCoinOrBombAsTotalCoins", () -> {
            GameEngine engine = singleEngine();
            engine.addInteractiveElement(new SkinCoin(100, 100, new BlueSkin()));
            engine.addInteractiveElement(new Bomb(200, 200));
            engine.addInteractiveElement(new HealthSource(300, 300));
            TestRunner.assertEquals("Non-coin elements must not increment totalCoins",
                    0, engine.getTotalCoins());
        });

        TestRunner.test("shouldReportAllCoinsCollectedWhenCoinCountEqualsTotal", () -> {
            GameEngine engine = singleEngine();
            engine.addInteractiveElement(new YellowCoin(100, 100));
            engine.registerCoin();
            TestRunner.assertTrue("allCoinsCollected() must be true after collecting the only coin",
                    engine.allCoinsCollected());
        });

        TestRunner.test("shouldNotReportAllCoinsCollectedWithRemainingCoins", () -> {
            GameEngine engine = singleEngine();
            engine.addInteractiveElement(new YellowCoin(100, 100));
            engine.addInteractiveElement(new YellowCoin(200, 200));
            engine.registerCoin(); // collect only 1 of 2
            TestRunner.assertFalse("allCoinsCollected() must be false when coins remain",
                    engine.allCoinsCollected());
        });

        // ── Victory ───────────────────────────────────────────────────────────

        TestRunner.test("shouldTriggerVictoryWhenFinishZoneReachedWithAllCoinsCollected", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p);

            YellowCoin coin = new YellowCoin(100, 100);
            engine.addInteractiveElement(coin);
            engine.registerCoin(); // manually collect it

            SafeZone finish = new SafeZone(100, 100, 50, 50, SafeZoneType.FINISH);
            engine.addInteractiveElement(finish);

            finish.onOverlap(p, engine);

            TestRunner.assertTrue("Victory must trigger when all coins are collected and FINISH is reached",
                    engine.isVictory());
        });

        TestRunner.test("shouldNotTriggerVictoryWhenCoinsAreMissing", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p);
            engine.addInteractiveElement(new YellowCoin(500, 500)); // not collected

            SafeZone finish = new SafeZone(100, 100, 50, 50, SafeZoneType.FINISH);
            engine.addInteractiveElement(finish);
            finish.onOverlap(p, engine);

            TestRunner.assertFalse("Victory must not trigger with uncollected coins",
                    engine.isVictory());
        });

        TestRunner.test("shouldStopUpdatingAfterVictory", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p);

            // Force victory with no coins.
            engine.triggerVictory();
            TestRunner.assertTrue("Victory must be set before this assertion", engine.isVictory());

            // Place a bomb right on the player.
            Bomb bomb = new Bomb(100, 100);
            engine.addInteractiveElement(bomb);

            engine.update(DT); // engine must be frozen

            TestRunner.assertTrue("Engine must not process collisions after victory is set",
                    p.isAlive());
        });

        // ── Game Over ─────────────────────────────────────────────────────────

        TestRunner.test("shouldSetGameOverWhenAllPlayersAreDead", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p);
            p.die();
            engine.update(DT);
            TestRunner.assertTrue("Game over must be set when all players die", engine.isGameOver());
        });

        TestRunner.test("shouldNotSetGameOverWhileAnyPlayerIsStillAlive", () -> {
            GameEngine engine = singleEngine();
            Player p1 = new Player(1, 100, 100, new RedSkin(), 1);
            Player p2 = new Player(2, 200, 200, new RedSkin(), 1);
            engine.addPlayer(p1);
            engine.addPlayer(p2);
            p1.die();
            engine.update(DT);
            TestRunner.assertFalse("Game over must not trigger while at least one player lives",
                    engine.isGameOver());
        });

        TestRunner.test("shouldStopUpdatingAfterGameOver", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 500, 500, new RedSkin(), 1);
            engine.addPlayer(p);
            p.die();
            engine.update(DT); // sets gameOver

            // Coin placed right on player; if engine still runs, it would register.
            engine.addInteractiveElement(new YellowCoin(500, 500));
            engine.update(DT);

            TestRunner.assertEquals("Engine must not register coins after game over",
                    0, engine.getCoinCount());
        });

        // ── Collision pipeline ────────────────────────────────────────────────

        TestRunner.test("shouldKillPlayerWhenTouchingAliveEnemy", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p);

            // Static enemy (speed=0) placed exactly on the player.
            Enemy e = new Enemy(100, 100, 0, 24,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL, 0, 0));
            engine.addEnemy(e);

            engine.update(DT);

            TestRunner.assertFalse("Player must die when colliding with a live enemy", p.isAlive());
        });

        TestRunner.test("shouldNotKillPlayerWhenEnemyIsDead", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p);

            Enemy e = new Enemy(100, 100, 0, 24,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL));
            e.eliminate();
            engine.addEnemy(e);

            engine.update(DT);

            TestRunner.assertTrue("Player must not be killed by a dead enemy", p.isAlive());
        });

        TestRunner.test("shouldNotProcessOverlapWithInactiveElement", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p);

            Bomb bomb = new Bomb(100, 100);
            engine.addInteractiveElement(bomb);
            bomb.deactivate(); // deactivate before update

            engine.update(DT);

            TestRunner.assertTrue("Deactivated element must not affect player", p.isAlive());
        });

        TestRunner.test("shouldCollectYellowCoinViaEngineUpdateCollisionPipeline", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p);
            engine.addInteractiveElement(new YellowCoin(100, 100)); // exactly on player

            engine.update(DT);

            TestRunner.assertEquals("Engine update must collect overlapping coin",
                    1, engine.getCoinCount());
        });

        // ── Checkpoint respawn flow ───────────────────────────────────────────

        TestRunner.test("shouldRespawnAtCheckpointCoordAfterDyingPostCheckpoint", () -> {
            GameEngine engine = singleEngine();
            Player p = new Player(1, 50, 50, new RedSkin(), 3);
            engine.addPlayer(p);

            // Player touches the checkpoint.
            SafeZone checkpoint = new SafeZone(300, 200, 60, 60, SafeZoneType.CHECKPOINT);
            checkpoint.onOverlap(p, engine);

            // Player dies and respawns.
            p.die();

            TestRunner.assertEquals("Player X after death must be checkpoint X",
                    300, p.getX(), 0.5);
            TestRunner.assertEquals("Player Y after death must be checkpoint Y",
                    200, p.getY(), 0.5);
        });

        // ── getActivePlayers ──────────────────────────────────────────────────

        TestRunner.test("shouldReturnOnlyAlivePlayersFromGetActivePlayers", () -> {
            GameEngine engine = singleEngine();
            Player alive = new Player(1, 100, 100, new RedSkin(), 1);
            Player dead  = new Player(2, 200, 200, new RedSkin(), 1);
            engine.addPlayer(alive);
            engine.addPlayer(dead);
            dead.die();

            TestRunner.assertEquals("getActivePlayers() must return only alive players",
                    1, engine.getActivePlayers().size());
        });
    }

    private static GameEngine singleEngine() {
        return new GameEngine(new SinglePlayerMode());
    }
}