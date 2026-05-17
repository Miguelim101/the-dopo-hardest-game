package tests;

public class DopoTestSuite {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   THE DOPO HARDEST GAME — Test Suite     ║");
        System.out.println("╚══════════════════════════════════════════╝");

        RectangleTests.run();
        PlayerTests.run();
        SkinStateTests.run();
        EnemyMovementTests.run();
        InteractiveElementTests.run();
        GameModeTests.run();
        MachineProfileTests.run();
        GameEngineTests.run();

        TestRunner.printSummary();
    }
}