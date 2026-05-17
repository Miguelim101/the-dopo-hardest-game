package tests;

import java.util.ArrayList;
import java.util.List;
import domain.*;

/**
 * Zero-dependency test runner.
 * Each assert method throws AssertionError on failure so the runner can
 * report it. Results are printed to stdout.
 */
public final class TestRunner {

    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failures = new ArrayList<>();

    // ------------------------------------------------------------------
    // Assertion helpers
    // ------------------------------------------------------------------

    public static void assertTrue(String msg, boolean condition) {
        if (!condition) throw new AssertionError("Expected TRUE — " + msg);
    }

    public static void assertFalse(String msg, boolean condition) {
        if (condition) throw new AssertionError("Expected FALSE — " + msg);
    }

    public static void assertEquals(String msg, double expected, double actual, double delta) {
        if (Math.abs(expected - actual) > delta)
            throw new AssertionError(
                    String.format("Expected %.4f ± %.4f but was %.4f — %s", expected, delta, actual, msg));
    }

    public static void assertEquals(String msg, int expected, int actual) {
        if (expected != actual)
            throw new AssertionError(
                    String.format("Expected %d but was %d — %s", expected, actual, msg));
    }

    public static void assertNotNull(String msg, Object obj) {
        if (obj == null) throw new AssertionError("Expected non-null — " + msg);
    }

    public static void assertNotSame(String msg, Object a, Object b) {
        if (a == b) throw new AssertionError("Expected different instances — " + msg);
    }

    public static void assertSame(String msg, Object expected, Object actual) {
        if (expected != actual)
            throw new AssertionError("Expected same instance — " + msg);
    }

    // ------------------------------------------------------------------
    // Test registration
    // ------------------------------------------------------------------

    @FunctionalInterface
    public interface TestCase {
        void run() throws Exception;
    }

    public static void test(String name, TestCase tc) {
        try {
            tc.run();
            System.out.println("  [PASS] " + name);
            passed++;
        } catch (AssertionError | Exception e) {
            String msg = "  [FAIL] " + name + "\n         " + e.getMessage();
            System.out.println(msg);
            failures.add(msg);
            failed++;
        }
    }

    public static void section(String title) {
        System.out.println("\n── " + title + " ──");
    }

    public static void printSummary() {
        System.out.println("\n══════════════════════════════════════════");
        System.out.printf("  Results: %d passed, %d failed%n", passed, failed);
        System.out.println("══════════════════════════════════════════");
        if (!failures.isEmpty()) {
            System.out.println("Failed tests:");
            failures.forEach(System.out::println);
        }
    }
}