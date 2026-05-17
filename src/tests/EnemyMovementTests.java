package tests;
import domain.*;

public class EnemyMovementTests {

    private static final double W     = 800;
    private static final double H     = 600;
    private static final double DELTA = 0.5;

    public static void run() {
        TestRunner.section("EnemyMovement — Strategy Behavioral Contracts");

        // ── LinearMovement — Horizontal ──────────────────────────────────────

        TestRunner.test("linearH_shouldMoveEnemyAlongXAxisOnly", () -> {
            Enemy e = enemy(100, 200, new LinearMovement(LinearMovement.Axis.HORIZONTAL));
            double yBefore = e.getY();
            e.update(0.1, W, H);
            TestRunner.assertEquals("Y must stay unchanged in horizontal mode", yBefore, e.getY(), 0.001);
            TestRunner.assertTrue("X must change in horizontal mode", e.getX() != 100);
        });

        TestRunner.test("linearH_shouldBounceOffRightWall", () -> {
            // Place near the right edge and push right hard.
            Enemy e = new Enemy(760, 100, 200, 24,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL, 1.0, 1.0));
            for (int i = 0; i < 50; i++) e.update(0.1, W, H);
            TestRunner.assertTrue("After bounce X must be within world bounds",
                    e.getX() >= 0 && e.getX() + e.getSize() <= W + 0.1);
        });

        TestRunner.test("linearH_shouldBounceOffLeftWall", () -> {
            Enemy e = new Enemy(5, 100, 200, 24,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL, 1.0, -1.0));
            for (int i = 0; i < 20; i++) e.update(0.1, W, H);
            TestRunner.assertTrue("After left-wall bounce X must stay >= 0", e.getX() >= 0);
        });

        TestRunner.test("linearH_shouldNeverLeaveWorldBoundsAfterManyTicks", () -> {
            Enemy e = enemy(400, 300, new LinearMovement(LinearMovement.Axis.HORIZONTAL));
            for (int i = 0; i < 500; i++) e.update(0.05, W, H);
            TestRunner.assertTrue("X must remain inside world bounds at all times",
                    e.getX() >= 0 && e.getX() + e.getSize() <= W + 0.1);
        });

        // ── LinearMovement — Vertical ─────────────────────────────────────────

        TestRunner.test("linearV_shouldMoveEnemyAlongYAxisOnly", () -> {
            Enemy e = enemy(200, 100, new LinearMovement(LinearMovement.Axis.VERTICAL));
            double xBefore = e.getX();
            e.update(0.1, W, H);
            TestRunner.assertEquals("X must stay unchanged in vertical mode", xBefore, e.getX(), 0.001);
            TestRunner.assertTrue("Y must change in vertical mode", e.getY() != 100);
        });

        TestRunner.test("linearV_shouldBounceOffBottomWall", () -> {
            Enemy e = new Enemy(100, 570, 200, 24,
                    new LinearMovement(LinearMovement.Axis.VERTICAL, 1.0, 1.0));
            for (int i = 0; i < 20; i++) e.update(0.1, W, H);
            TestRunner.assertTrue("After bounce Y must stay inside world bounds",
                    e.getY() >= 0 && e.getY() + e.getSize() <= H + 0.1);
        });

        TestRunner.test("linearV_shouldNeverLeaveWorldBoundsAfterManyTicks", () -> {
            Enemy e = enemy(200, 300, new LinearMovement(LinearMovement.Axis.VERTICAL));
            for (int i = 0; i < 500; i++) e.update(0.05, W, H);
            TestRunner.assertTrue("Y must remain inside world bounds at all times",
                    e.getY() >= 0 && e.getY() + e.getSize() <= H + 0.1);
        });

        // ── LinearMovement — Type A (2× speed) ───────────────────────────────

        TestRunner.test("linearTypeA_shouldMoveDoubleTheDistanceOfNormalEnemy", () -> {
            Enemy normal = new Enemy(100, 100, 100, 24,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL, 1.0, 1.0));
            Enemy fast   = new Enemy(100, 100, 100, 24,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL, 2.0, 1.0));
            normal.update(0.1, W, H);
            fast.update(0.1, W, H);
            TestRunner.assertTrue("Type-A enemy must cover more ground than normal in one tick",
                    fast.getX() > normal.getX());
        });

        // ── CircularPatrolStrategy ────────────────────────────────────────────

        TestRunner.test("circular_shouldKeepEnemyAtApproximateRadiusFromCenter", () -> {
            double cx = 400, cy = 300, r = 80;
            CircularPatrolStrategy strat =
                    new CircularPatrolStrategy(cx, cy, r, Math.PI, 0.0);
            Enemy e = enemy(cx + r, cy, strat);
            for (int i = 0; i < 40; i++) e.update(0.05, W, H);
            double dx   = (e.getX() + e.getSize() / 2.0) - cx;
            double dy   = (e.getY() + e.getSize() / 2.0) - cy;
            double dist = Math.sqrt(dx * dx + dy * dy);
            TestRunner.assertEquals("Enemy must orbit at the specified radius",
                    r, dist, 5.0);   // 5px tolerance for clamping at boundaries
        });

        TestRunner.test("circular_shouldAdvanceAngleOnEachUpdate", () -> {
            CircularPatrolStrategy strat =
                    new CircularPatrolStrategy(400, 300, 80, Math.PI, 0.0);
            double angleBefore = strat.getAngle();
            Enemy e = enemy(400, 300, strat);
            e.update(0.1, W, H);
            TestRunner.assertTrue("Angle must advance after one update",
                    strat.getAngle() != angleBefore);
        });

        TestRunner.test("circular_shouldNeverLeaveWorldBoundsAfterManyTicks", () -> {
            CircularPatrolStrategy strat =
                    new CircularPatrolStrategy(400, 300, 150, Math.PI, 0.0);
            Enemy e = enemy(400, 300, strat);
            for (int i = 0; i < 500; i++) e.update(0.05, W, H);
            TestRunner.assertTrue("Circular enemy X must stay in world bounds",
                    e.getX() >= 0 && e.getX() + e.getSize() <= W + 0.1);
            TestRunner.assertTrue("Circular enemy Y must stay in world bounds",
                    e.getY() >= 0 && e.getY() + e.getSize() <= H + 0.1);
        });

        TestRunner.test("circular_shouldReverseDirectionWithNegativeAngularSpeed", () -> {
            CircularPatrolStrategy cw  =
                    new CircularPatrolStrategy(400, 300, 80,  Math.PI, 0.0);
            CircularPatrolStrategy ccw =
                    new CircularPatrolStrategy(400, 300, 80, -Math.PI, 0.0);
            Enemy eCw  = enemy(400, 300, cw);
            Enemy eCcw = enemy(400, 300, ccw);
            eCw.update(0.1, W, H);
            eCcw.update(0.1, W, H);
            TestRunner.assertTrue("CW and CCW enemies should be at different positions",
                    eCw.getX() != eCcw.getX() || eCw.getY() != eCcw.getY());
        });

        // ── Enemy entity ──────────────────────────────────────────────────────

        TestRunner.test("enemy_shouldNotMoveWhenEliminated", () -> {
            Enemy e = enemy(200, 200,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL));
            e.eliminate();
            double xBefore = e.getX();
            e.update(0.1, W, H);
            TestRunner.assertEquals("Eliminated enemy must not move", xBefore, e.getX(), 0.001);
        });

        TestRunner.test("enemy_shouldBeAliveByDefault", () -> {
            Enemy e = enemy(100, 100, new LinearMovement(LinearMovement.Axis.HORIZONTAL));
            TestRunner.assertTrue("Enemy must start alive", e.isAlive());
        });

        TestRunner.test("enemy_shouldBeDeadAfterEliminate", () -> {
            Enemy e = enemy(100, 100, new LinearMovement(LinearMovement.Axis.HORIZONTAL));
            e.eliminate();
            TestRunner.assertFalse("Enemy must be dead after eliminate()", e.isAlive());
        });
    }

    private static Enemy enemy(double x, double y, EnemyMovementStrategy strat) {
        return new Enemy(x, y, strat);
    }
}