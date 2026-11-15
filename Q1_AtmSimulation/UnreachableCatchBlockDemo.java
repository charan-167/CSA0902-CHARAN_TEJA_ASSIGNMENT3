package Q1_AtmSimulation;

/**
 * Demonstrates what happens when a broader catch block is placed before a narrower one.
 * Notice: This file documents the compilation error "exception already caught".
 */
public class UnreachableCatchBlockDemo {
    public static void testOrder() {
        try {
            int result = 10 / 0;
            System.out.println("Result: " + result);
        } catch (Exception e) {
            System.out.println("Generic Exception caught: " + e.getMessage());
        }
        /*
        // UNCOMMENTING THE BLOCK BELOW CAUSES A COMPILE-TIME ERROR:
        // "java: exception java.lang.ArithmeticException has already been caught"
        catch (ArithmeticException ae) {
            System.out.println("ArithmeticException caught: " + ae.getMessage());
        }
        */
    }

    public static void main(String[] args) {
        System.out.println("Compilation rule demonstration: Superclass catch before subclass catch causes unreachable code error.");
        testOrder();
    }
}
