package tests;
import domain.*;

import java.util.ArrayList;
import java.util.List;

public class MachineProfileTests {

    public static void run() {
        TestRunner.section("MachineProfile — AI Strategy Behavioral Contracts");

        // ── RandomMachine ──────────────────────────────────────────────────────

        TestRunner.test("randomMachine_shouldProduceNonZeroVelocityOverTime", () -> {
            RandomMachine ai = new RandomMachine(7L);
            Player p = new Player(2, 200, 200, new RedSkin(), 1);
            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();
            List<InteractiveElement> els = new ArrayList<>();

            boolean moved = false;
            for (int i = 0; i < 30; i++) {
                ai.control(p, opp, enemies, els, 0.1);
                if (p.getVelocityX() != 0 || p.getVelocityY() != 0) { moved = true; break; }
            }
            TestRunner.assertTrue("RandomMachine must produce movement within 30 ticks", moved);
        });

        TestRunner.test("randomMachine_shouldChangedDirectionEventually", () -> {
            RandomMachine ai = new RandomMachine(99L);
            Player p = new Player(2, 200, 200, new RedSkin(), 1);
            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();
            List<InteractiveElement> els = new ArrayList<>();

            double firstVx = -9999, firstVy = -9999;
            boolean changed = false;
            for (int i = 0; i < 200; i++) {
                ai.control(p, opp, enemies, els, 0.05);
                if (firstVx == -9999) { firstVx = p.getVelocityX(); firstVy = p.getVelocityY(); }
                else if (p.getVelocityX() != firstVx || p.getVelocityY() != firstVy) {
                    changed = true; break;
                }
            }
            TestRunner.assertTrue("RandomMachine must change direction over time", changed);
        });

        TestRunner.test("randomMachine_shouldOnlySetVelocityValues_minus1_0_or_1", () -> {
            RandomMachine ai = new RandomMachine(13L);
            Player p = new Player(2, 200, 200, new RedSkin(), 1);
            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();
            List<InteractiveElement> els = new ArrayList<>();

            for (int i = 0; i < 100; i++) {
                ai.control(p, opp, enemies, els, 0.05);
                double vx = p.getVelocityX();
                double vy = p.getVelocityY();
                TestRunner.assertTrue(
                        "RandomMachine velocity components must be -1, 0, or 1 — got vx=" + vx,
                        vx == -1.0 || vx == 0.0 || vx == 1.0);
                TestRunner.assertTrue(
                        "RandomMachine velocity components must be -1, 0, or 1 — got vy=" + vy,
                        vy == -1.0 || vy == 0.0 || vy == 1.0);
            }
        });

        // ── ExpertMachine ──────────────────────────────────────────────────────

        TestRunner.test("expertMachine_shouldMoveTowardNearestCoinWhenNoEnemyIsClose", () -> {
            ExpertMachine ai = new ExpertMachine();
            Player machine = new Player(2, 100, 100, new RedSkin(), 1);

            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();
            List<InteractiveElement> els = new ArrayList<>();

            // Coin placed directly to the right.
            els.add(new YellowCoin(500, 100));

            ai.control(machine, opp, enemies, els, 0.1);

            TestRunner.assertTrue("ExpertMachine must set positive vx toward coin on the right",
                    machine.getVelocityX() > 0);
            TestRunner.assertEquals("ExpertMachine vy must be zero when coin is aligned on Y",
                    0.0, machine.getVelocityY(), 0.01);
        });

        TestRunner.test("expertMachine_shouldFleeFromNearbyEnemy", () -> {
            ExpertMachine ai = new ExpertMachine();
            // Machine is at (100,100). Enemy placed 50px to the right (< 80px avoidance).
            Player machine = new Player(2, 100, 100, new RedSkin(), 1);

            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();
            enemies.add(new Enemy(150, 100,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL)));
            List<InteractiveElement> els = new ArrayList<>();

            ai.control(machine, opp, enemies, els, 0.1);

            // Enemy is to the right → machine must flee left (vx < 0).
            TestRunner.assertTrue("ExpertMachine must flee left from an enemy on the right",
                    machine.getVelocityX() < 0);
        });

        TestRunner.test("expertMachine_shouldHoldStillWhenNoCoinsAndNoEnemiesNearby", () -> {
            ExpertMachine ai = new ExpertMachine();
            Player machine = new Player(2, 100, 100, new RedSkin(), 1);

            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();
            List<InteractiveElement> els = new ArrayList<>();

            ai.control(machine, opp, enemies, els, 0.1);

            TestRunner.assertEquals("ExpertMachine must stay still when no targets exist",
                    0.0, machine.getVelocityX(), 0.001);
            TestRunner.assertEquals("ExpertMachine must stay still when no targets exist",
                    0.0, machine.getVelocityY(), 0.001);
        });

        TestRunner.test("expertMachine_shouldIgnoreDeadEnemiesForAvoidance", () -> {
            ExpertMachine ai = new ExpertMachine();
            Player machine = new Player(2, 100, 100, new RedSkin(), 1);

            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();
            Enemy dead = new Enemy(110, 100,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL));
            dead.eliminate();
            enemies.add(dead);

            List<InteractiveElement> els = new ArrayList<>();
            // Coin far to the right; no live enemies → should move toward coin.
            els.add(new YellowCoin(600, 100));

            ai.control(machine, opp, enemies, els, 0.1);

            TestRunner.assertTrue("ExpertMachine must not flee from a dead enemy",
                    machine.getVelocityX() > 0);
        });

        TestRunner.test("expertMachine_shouldIgnoreInactiveSkinCoinsWhenSeekingCoins", () -> {
            ExpertMachine ai = new ExpertMachine();
            Player machine = new Player(2, 100, 100, new RedSkin(), 1);

            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();

            // SkinCoin does not count as a coin — ExpertMachine should not target it.
            List<InteractiveElement> els = new ArrayList<>();
            SkinCoin sc = new SkinCoin(150, 100, new BlueSkin());
            els.add(sc);

            ai.control(machine, opp, enemies, els, 0.1);

            // No real coin → should stay still.
            TestRunner.assertEquals("ExpertMachine must not target SkinCoin as a goal",
                    0.0, machine.getVelocityX(), 0.001);
        });

        TestRunner.test("expertMachine_shouldPrioritizeEnemyFlightOverCoinChase", () -> {
            ExpertMachine ai = new ExpertMachine();
            // Coin to the right, but enemy is also to the right and close.
            Player machine = new Player(2, 100, 100, new RedSkin(), 1);

            List<Player> opp     = new ArrayList<>();
            List<Enemy>  enemies = new ArrayList<>();
            enemies.add(new Enemy(140, 100,
                    new LinearMovement(LinearMovement.Axis.HORIZONTAL)));

            List<InteractiveElement> els = new ArrayList<>();
            els.add(new YellowCoin(500, 100));

            ai.control(machine, opp, enemies, els, 0.1);

            // Enemy avoidance must dominate coin chase.
            TestRunner.assertTrue("ExpertMachine must flee from nearby enemy rather than chase coin",
                    machine.getVelocityX() < 0);
        });
    }
}