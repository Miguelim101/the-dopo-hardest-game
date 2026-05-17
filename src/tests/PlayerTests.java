package tests;
import domain.*;

public class PlayerTests {

    private static final double DT    = 0.1;
    private static final double W     = 800;
    private static final double H     = 600;
    private static final double DELTA = 0.5;

    public static void run() {
        TestRunner.section("Player — State & Life Integrity");

        TestRunner.test("shouldDieWhenLastLifeIsLost", () -> {
            Player p = makePlayer(1, new RedSkin());
            p.die();
            TestRunner.assertFalse("Player with 1 life should be dead after die()", p.isAlive());
        });

        TestRunner.test("shouldNotDieOnFirstHitWithMoreThanOneLife", () -> {
            Player p = makePlayerWithLives(3);
            p.die();
            TestRunner.assertTrue("Player still has lives and must remain alive", p.isAlive());
        });

        TestRunner.test("shouldDecrementLivesOnEachDie", () -> {
            Player p = makePlayerWithLives(3);
            p.die();
            TestRunner.assertEquals("Lives after one die()", 2, p.getLives());
            p.die();
            TestRunner.assertEquals("Lives after two die()", 1, p.getLives());
        });

        TestRunner.test("shouldRespawnAtSpawnPointAfterDieWithRemainingLives", () -> {
            Player p = new Player(1, 300, 200, new RedSkin(), 3);
            p.setVelocity(1, 1);
            p.update(DT, W, H);   // move away from spawn
            p.die();              // loses 1 life, respawns
            TestRunner.assertEquals("Respawned X", 300, p.getX(), DELTA);
            TestRunner.assertEquals("Respawned Y", 200, p.getY(), DELTA);
        });

        TestRunner.test("shouldNotMoveWhenDead", () -> {
            Player p = makePlayer(1, new RedSkin());
            p.setVelocity(1, 0);
            p.die();                     // now dead
            double xBefore = p.getX();
            p.update(DT, W, H);          // should be no-op
            TestRunner.assertEquals("Dead player must not move X", xBefore, p.getX(), 0.001);
        });

        TestRunner.test("shouldUpdateSpawnWhenSetSpawnIsCalled", () -> {
            Player p = makePlayer(1, new RedSkin());
            p.setSpawn(555, 333);
            TestRunner.assertEquals("Spawn X updated", 555, p.getSpawnX(), DELTA);
            TestRunner.assertEquals("Spawn Y updated", 333, p.getSpawnY(), DELTA);
        });

        TestRunner.test("shouldReviveDeadPlayerWhenAddLifeIsCalled", () -> {
            Player p = makePlayer(1, new RedSkin());
            p.die();
            TestRunner.assertFalse("Must be dead before addLife", p.isAlive());
            p.addLife();
            TestRunner.assertTrue("addLife() must revive dead player", p.isAlive());
        });

        TestRunner.test("shouldClampPositionInsideWorldBounds", () -> {
            Player p = new Player(1, 0, 0, new RedSkin(), 1);
            p.setVelocity(-10, -10);     // push hard toward negative
            p.update(DT, W, H);
            TestRunner.assertTrue("X must stay >= 0", p.getX() >= 0);
            TestRunner.assertTrue("Y must stay >= 0", p.getY() >= 0);
        });

        TestRunner.test("shouldNotExceedRightOrBottomWorldBoundary", () -> {
            Player p = new Player(1, W - 1, H - 1, new RedSkin(), 1);
            p.setVelocity(10, 10);
            p.update(DT, W, H);
            double size = p.getBounds().getWidth();
            TestRunner.assertTrue("X must not exceed right boundary",  p.getX() + size <= W + 0.001);
            TestRunner.assertTrue("Y must not exceed bottom boundary", p.getY() + size <= H + 0.001);
        });

        TestRunner.test("shouldDelegateSkinStateChangeToNewSkin", () -> {
            Player p = makePlayer(1, new RedSkin());
            p.setSkinState(new BlueSkin());
            TestRunner.assertEquals("Size multiplier should reflect BlueSkin",
                    1.5, p.getSkinState().getSizeMultiplier(), 0.001);
        });

        TestRunner.test("shouldMoveAtHigherSpeedWithBlueSkinThanRedSkin", () -> {
            Player red  = new Player(1, 100, 100, new RedSkin(),  1);
            Player blue = new Player(2, 100, 100, new BlueSkin(), 1);
            red.setVelocity(1, 0);
            blue.setVelocity(1, 0);
            red.update(DT, W, H);
            blue.update(DT, W, H);
            TestRunner.assertTrue("BlueSkin player should travel farther than RedSkin",
                    blue.getX() > red.getX());
        });

        TestRunner.test("shouldResetVelocityToZeroAfterRespawn", () -> {
            Player p = makePlayerWithLives(2);
            p.setVelocity(5, 5);
            p.die();
            TestRunner.assertEquals("VelocityX reset on respawn", 0.0, p.getVelocityX(), 0.001);
            TestRunner.assertEquals("VelocityY reset on respawn", 0.0, p.getVelocityY(), 0.001);
        });
    }

    private static Player makePlayer(int id, SkinState skin) {
        return new Player(id, 100, 100, skin, 1);
    }

    private static Player makePlayerWithLives(int lives) {
        return new Player(1, 100, 100, new RedSkin(), lives);
    }
}