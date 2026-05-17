package tests;
import domain.*;

public class RectangleTests {

    public static void run() {
        TestRunner.section("Rectangle — Collision Geometry");

        TestRunner.test("shouldDetectOverlapWhenRectsShare1Pixel", () -> {
            Rectangle a = new Rectangle(0, 0, 10, 10);
            Rectangle b = new Rectangle(9, 9, 10, 10);
            TestRunner.assertTrue("Rects that share a pixel should overlap", a.overlaps(b));
        });

        TestRunner.test("shouldNotOverlapWhenRectsAreTouching", () -> {
            // Strictly adjacent (not overlapping).
            Rectangle a = new Rectangle(0, 0, 10, 10);
            Rectangle b = new Rectangle(10, 0, 10, 10);
            TestRunner.assertFalse("Touching (not overlapping) rects should not collide", a.overlaps(b));
        });

        TestRunner.test("shouldNotOverlapWhenRectsAreClearlyApart", () -> {
            Rectangle a = new Rectangle(0, 0, 10, 10);
            Rectangle b = new Rectangle(100, 100, 10, 10);
            TestRunner.assertFalse("Distant rects must not report overlap", a.overlaps(b));
        });

        TestRunner.test("shouldBeSymmetricOverlapCheck", () -> {
            Rectangle a = new Rectangle(0, 0, 20, 20);
            Rectangle b = new Rectangle(15, 15, 20, 20);
            TestRunner.assertTrue("a.overlaps(b) and b.overlaps(a) must agree", a.overlaps(b) == b.overlaps(a));
        });

        TestRunner.test("shouldDetectFullContainment", () -> {
            Rectangle outer = new Rectangle(0, 0, 100, 100);
            Rectangle inner = new Rectangle(10, 10, 10, 10);
            TestRunner.assertTrue("Fully contained rect should overlap its container", outer.overlaps(inner));
        });
    }
}