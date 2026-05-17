package tests;
import domain.*;

public class GameModeTests {

    public static void run() {
        TestRunner.section("GameMode — Mode Behavioral Contracts");

        // ── SinglePlayerMode ──────────────────────────────────────────────────

        TestRunner.test("singlePlayer_shouldNotKillPlayerOnAnyCollisionWithOtherPlayer", () -> {
            GameEngine engine = new GameEngine(new SinglePlayerMode());
            Player p1 = new Player(1, 100, 100, new RedSkin(), 1);
            Player p2 = new Player(2, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p1);
            engine.addPlayer(p2);
            engine.update(0.016);
            // In single-player, no inter-player collisions; p1 alive.
            TestRunner.assertTrue("Single-player mode must not kill players via overlap",
                    p1.isAlive());
        });

        TestRunner.test("singlePlayer_shouldNotApplyMachineControl", () -> {
            GameEngine engine = new GameEngine(new SinglePlayerMode());
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            p.setVelocity(0, 0);
            engine.addPlayer(p);
            engine.update(0.016);
            // velocity untouched by mode
            TestRunner.assertEquals("SinglePlayer should not alter velocity",
                    0.0, p.getVelocityX(), 0.001);
        });

        // ── PvsPMode ──────────────────────────────────────────────────────────

        TestRunner.test("pvsP_shouldKillBothPlayersWhenTheyOverlap", () -> {
            GameEngine engine = new GameEngine(new PvsPMode());
            Player p1 = new Player(1, 100, 100, new RedSkin(), 1);
            Player p2 = new Player(2, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p1);
            engine.addPlayer(p2);
            engine.update(0.016);
            TestRunner.assertFalse("PvsP: player 1 must die on overlap", p1.isAlive());
            TestRunner.assertFalse("PvsP: player 2 must die on overlap", p2.isAlive());
        });

        TestRunner.test("pvsP_shouldNotKillPlayersWhenTheyAreApart", () -> {
            GameEngine engine = new GameEngine(new PvsPMode());
            Player p1 = new Player(1,   0, 0, new RedSkin(), 1);
            Player p2 = new Player(2, 500, 0, new RedSkin(), 1);
            engine.addPlayer(p1);
            engine.addPlayer(p2);
            engine.update(0.016);
            TestRunner.assertTrue("PvsP: separated players must not die", p1.isAlive());
            TestRunner.assertTrue("PvsP: separated players must not die", p2.isAlive());
        });

        TestRunner.test("pvsP_shouldSetGameOverWhenBothPlayersDie", () -> {
            GameEngine engine = new GameEngine(new PvsPMode());
            Player p1 = new Player(1, 100, 100, new RedSkin(), 1);
            Player p2 = new Player(2, 100, 100, new RedSkin(), 1);
            engine.addPlayer(p1);
            engine.addPlayer(p2);
            engine.update(0.016);
            TestRunner.assertTrue("Game over must be set when all players die in PvsP",
                    engine.isGameOver());
        });

        TestRunner.test("pvsP_shouldNotApplyMachineControl", () -> {
            GameEngine engine = new GameEngine(new PvsPMode());
            Player p1 = new Player(1, 0, 0, new RedSkin(), 1);
            Player p2 = new Player(2, 500, 0, new RedSkin(), 1);
            engine.addPlayer(p1);
            engine.addPlayer(p2);
            double vx1Before = p1.getVelocityX();
            double vx2Before = p2.getVelocityX();
            engine.update(0.016);
            // PvsP never sets velocity; initial velocities stay zero (players are apart so still alive)
            // We just assert velocities were never forcibly changed by the mode.
            TestRunner.assertEquals("PvsP must not set velocity for player 1",
                    vx1Before, p1.getVelocityX(), 0.001);
            TestRunner.assertEquals("PvsP must not set velocity for player 2",
                    vx2Before, p2.getVelocityX(), 0.001);
        });

        // ── PvsMMode ──────────────────────────────────────────────────────────

        TestRunner.test("pvsM_shouldApplyRandomMachineControlToSecondPlayer", () -> {
            GameEngine engine = new GameEngine(new PvsMMode(new RandomMachine(42L)));
            Player human   = new Player(1, 100, 100, new RedSkin(), 1);
            Player machine = new Player(2, 400, 400, new RedSkin(), 1);
            engine.addPlayer(human);
            engine.addPlayer(machine);

            // Run multiple ticks; RandomMachine will eventually set a non-zero velocity.
            for (int i = 0; i < 20; i++) engine.update(0.05);

            double vx = machine.getVelocityX();
            double vy = machine.getVelocityY();
            TestRunner.assertTrue("RandomMachine must eventually produce a non-zero velocity",
                    vx != 0.0 || vy != 0.0);
        });

        TestRunner.test("pvsM_shouldNotApplyMachineControlToHumanPlayer", () -> {
            GameEngine engine = new GameEngine(new PvsMMode(new RandomMachine(1L)));
            Player human   = new Player(1, 100, 100, new RedSkin(), 1);
            Player machine = new Player(2, 400, 400, new RedSkin(), 1);
            engine.addPlayer(human);
            engine.addPlayer(machine);
            // Human velocity starts at 0; engine must not change it.
            for (int i = 0; i < 10; i++) engine.update(0.05);
            TestRunner.assertEquals("PvsM must never alter human player velocity",
                    0.0, human.getVelocityX(), 0.001);
        });

        TestRunner.test("pvsM_shouldNotKillPlayersForOverlapping", () -> {
            GameEngine engine = new GameEngine(new PvsMMode(new RandomMachine(1L)));
            Player human   = new Player(1, 100, 100, new RedSkin(), 1);
            Player machine = new Player(2, 100, 100, new RedSkin(), 1); // same spot
            engine.addPlayer(human);
            engine.addPlayer(machine);
            engine.update(0.016);
            // PvsM does not penalise player-player overlap.
            TestRunner.assertTrue("PvsM must not kill human for overlapping machine player",
                    human.isAlive());
        });

        TestRunner.test("pvsM_shouldNotControlDeadMachinePlayer", () -> {
            GameEngine engine = new GameEngine(new PvsMMode(new ExpertMachine()));
            Player human   = new Player(1, 100, 100, new RedSkin(), 1);
            Player machine = new Player(2, 400, 400, new RedSkin(), 1);
            engine.addPlayer(human);
            engine.addPlayer(machine);
            machine.die(); // machine player dies externally

            machine.setVelocity(99, 99);  // sentinel value
            engine.update(0.016);         // should NOT reset velocity via machine control
            // ExpertMachine sets velocity to 0 when no coins; dead player should be skipped.
            TestRunner.assertEquals("Dead machine player must not be controlled",
                    99.0, machine.getVelocityX(), 0.001);
        });
    }
}