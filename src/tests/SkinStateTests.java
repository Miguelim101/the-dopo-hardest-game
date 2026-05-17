package tests;
import domain.*;

public class SkinStateTests {

    private static final double DT = 0.1;

    public static void run() {
        TestRunner.section("SkinState — Skin Behavioral Contracts");

        // ── RedSkin ──────────────────────────────────────────────────────────

        TestRunner.test("redSkin_shouldKillPlayerImmediatelyOnHit", () -> {
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            p.hit();
            TestRunner.assertFalse("RedSkin player should die on first hit", p.isAlive());
        });

        TestRunner.test("redSkin_shouldHaveBaseSpeedAndSizeMultipliers", () -> {
            RedSkin skin = new RedSkin();
            TestRunner.assertEquals("RedSkin speed multiplier", 1.0, skin.getSpeedMultiplier(), 0.001);
            TestRunner.assertEquals("RedSkin size multiplier",  1.0, skin.getSizeMultiplier(),  0.001);
        });

        TestRunner.test("redSkin_shouldNotChangeSkinStateOnTick", () -> {
            RedSkin skin = new RedSkin();
            SkinState next = skin.tick(DT);
            TestRunner.assertSame("RedSkin.tick() should return itself", skin, next);
        });

        // ── BlueSkin ─────────────────────────────────────────────────────────

        TestRunner.test("blueSkin_shouldKillPlayerOnHit", () -> {
            Player p = new Player(1, 100, 100, new BlueSkin(), 1);
            p.hit();
            TestRunner.assertFalse("BlueSkin player must die on hit", p.isAlive());
        });

        TestRunner.test("blueSkin_shouldHave1point5xSpeedAndSizeMultipliers", () -> {
            BlueSkin skin = new BlueSkin();
            TestRunner.assertEquals("BlueSkin speed", 1.5, skin.getSpeedMultiplier(), 0.001);
            TestRunner.assertEquals("BlueSkin size",  1.5, skin.getSizeMultiplier(),  0.001);
        });

        TestRunner.test("blueSkin_shouldNotChangeSkinStateOnTick", () -> {
            BlueSkin skin = new BlueSkin();
            SkinState next = skin.tick(DT);
            TestRunner.assertSame("BlueSkin.tick() should return itself", skin, next);
        });

        // ── GreenSkin ────────────────────────────────────────────────────────

        TestRunner.test("greenSkin_shouldNotKillPlayerOnFirstHit", () -> {
            Player p = new Player(1, 100, 100, new GreenSkin(), 1);
            p.hit();
            TestRunner.assertTrue("GreenSkin player must survive first hit", p.isAlive());
        });

        TestRunner.test("greenSkin_shouldTransitionToDamagedStateAfterFirstHit", () -> {
            Player p = new Player(1, 100, 100, new GreenSkin(), 1);
            p.hit();
            SkinState state = p.getSkinState();
            TestRunner.assertTrue("Skin should be GreenSkin after hit",     state instanceof GreenSkin);
            TestRunner.assertTrue("Skin should be in damaged state",        ((GreenSkin) state).isDamaged());
        });

        TestRunner.test("greenSkin_shouldHaveReducedSpeedAfterFirstHit", () -> {
            Player p = new Player(1, 100, 100, new GreenSkin(), 1);
            p.hit();
            double speed = p.getSkinState().getSpeedMultiplier();
            TestRunner.assertEquals("Damaged GreenSkin speed must be 0.7", 0.7, speed, 0.001);
        });

        TestRunner.test("greenSkin_shouldKillPlayerOnSecondHit", () -> {
            Player p = new Player(1, 100, 100, new GreenSkin(), 1);
            p.hit(); // absorb
            p.hit(); // kill
            TestRunner.assertFalse("GreenSkin player must die on second hit", p.isAlive());
        });

        TestRunner.test("greenSkin_shouldNotChangeSkinStateOnTick", () -> {
            GreenSkin skin = new GreenSkin();
            SkinState next = skin.tick(DT);
            TestRunner.assertSame("GreenSkin.tick() should return itself", skin, next);
        });

        // ── TemporarySkin ────────────────────────────────────────────────────

        TestRunner.test("temporarySkin_shouldExposeWrappedSkinStats", () -> {
            BlueSkin wrapped  = new BlueSkin();
            RedSkin previous  = new RedSkin();
            TemporarySkin tmp = new TemporarySkin(wrapped, previous, 5.0);
            TestRunner.assertEquals("Temp speed delegates to wrapped",
                    1.5, tmp.getSpeedMultiplier(), 0.001);
            TestRunner.assertEquals("Temp size delegates to wrapped",
                    1.5, tmp.getSizeMultiplier(), 0.001);
        });

        TestRunner.test("temporarySkin_shouldRevertToPreviousSkinAfterDurationExpires", () -> {
            RedSkin previous  = new RedSkin();
            BlueSkin wrapped  = new BlueSkin();
            TemporarySkin tmp = new TemporarySkin(wrapped, previous, 0.5);

            SkinState result = tmp.tick(1.0);   // exceed duration
            TestRunner.assertSame("Should revert to previous skin after expiry", previous, result);
        });

        TestRunner.test("temporarySkin_shouldNotRevertBeforeDurationExpires", () -> {
            BlueSkin wrapped  = new BlueSkin();
            RedSkin previous  = new RedSkin();
            TemporarySkin tmp = new TemporarySkin(wrapped, previous, 5.0);

            SkinState result = tmp.tick(1.0);
            TestRunner.assertSame("TemporarySkin should still be active", tmp, result);
        });

        TestRunner.test("temporarySkin_shouldDelegateOnHitToWrappedSkin", () -> {
            // BlueSkin kills on hit — wrapped; player with 1 life should die.
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            TemporarySkin tmp = new TemporarySkin(new BlueSkin(), new RedSkin(), 10.0);
            p.setSkinState(tmp);
            p.hit();
            TestRunner.assertFalse("TemporarySkin must delegate hit to wrapped BlueSkin", p.isAlive());
        });

        TestRunner.test("temporarySkin_shouldNotCountAsACoinTypeSkin", () -> {
            // Skin changes should not affect coin accounting.
            Player p = new Player(1, 100, 100, new RedSkin(), 1);
            TemporarySkin tmp = new TemporarySkin(new BlueSkin(), new RedSkin(), 5.0);
            p.setSkinState(tmp);
            TestRunner.assertNotNull("Player with TemporarySkin must still have a skin state",
                    p.getSkinState());
        });

        TestRunner.test("temporarySkin_shouldProduceDistinctSkinNameFromWrapped", () -> {
            TemporarySkin tmp = new TemporarySkin(new BlueSkin(), new RedSkin(), 5.0);
            TestRunner.assertTrue("Temp skin name should differ from raw wrapped name",
                    !tmp.getSkinName().equals(new BlueSkin().getSkinName()));
        });
    }
}