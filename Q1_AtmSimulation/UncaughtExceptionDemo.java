package Q1_AtmSimulation;

/**
 * Triggers an uncaught exception to demonstrate and explain the JVM default stack trace.
 */
public class UncaughtExceptionDemo {
    public static void methodC() {
        // Intentionally causes an uncaught NumberFormatException
        String invalidAmount = "1500ABC";
        System.out.println("Parsing invalid amount...");
        Double.parseDouble(invalidAmount);
    }

    public static void methodB() {
        methodC();
    }

    public static void methodA() {
        methodB();
    }

    public static void main(String[] args) {
        System.out.println("Starting call stack for uncaught exception demonstration...");
        methodA();
    }
}
