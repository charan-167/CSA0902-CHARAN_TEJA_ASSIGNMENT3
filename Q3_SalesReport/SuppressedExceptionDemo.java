package Q3_SalesReport;

/**
 * Demonstrates how try-with-resources handles suppressed exceptions.
 * When both the try block and close() throw exceptions, the close() exception
 * is attached as a suppressed exception to the primary exception rather than swallowing it.
 */
public class SuppressedExceptionDemo {

    static class FaultyResource implements AutoCloseable {
        private final String name;

        public FaultyResource(String name) {
            this.name = name;
        }

        public void doWork() throws Exception {
            throw new Exception("Exception in doWork() for " + name);
        }

        @Override
        public void close() throws Exception {
            throw new Exception("Exception in close() for " + name);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Demonstrating Try-With-Resources Suppressed Exceptions ===");
        try (FaultyResource r = new FaultyResource("DatabaseSocket")) {
            r.doWork();
        } catch (Exception e) {
            System.out.println("Primary Exception caught: " + e.getMessage());
            Throwable[] suppressed = e.getSuppressed();
            System.out.println("Suppressed exceptions count: " + suppressed.length);
            for (int i = 0; i < suppressed.length; i++) {
                System.out.printf("Suppressed [%d]: %s%n", i, suppressed[i].getMessage());
            }
        }
    }
}
