package Q1_AtmSimulation;

import java.io.File;

/**
 * Alternative Concept for Q1:
 * Using return error codes (e.g., -1 for hardware failure, -2 for format error, -3 for non-positive, -4 for insufficient funds)
 * and defensive checks (e.g. string validation) instead of throwing exceptions.
 */
public class AtmNoExceptionAlternative {
    public static final int SUCCESS = 0;
    public static final int ERR_HARDWARE_MISSING = -1;
    public static final int ERR_INVALID_FORMAT = -2;
    public static final int ERR_NON_POSITIVE_AMOUNT = -3;
    public static final int ERR_ACCOUNT_NOT_FOUND = -4;
    public static final int ERR_INSUFFICIENT_FUNDS = -5;

    public static boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) return false;
        boolean hasDot = false;
        int start = (str.charAt(0) == '-') ? 1 : 0;
        if (start == 1 && str.length() == 1) return false;
        for (int i = start; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '.') {
                if (hasDot) return false;
                hasDot = true;
            } else if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    public static int withdrawWithReturnCode(String cardFile, String accNum, String amountStr, double[] balanceRef) {
        // Step 1: Check hardware file
        File f = new File(cardFile);
        if (!f.exists()) {
            return ERR_HARDWARE_MISSING;
        }

        // Step 2: Validate numeric format without throwing NumberFormatException
        if (!isNumeric(amountStr)) {
            return ERR_INVALID_FORMAT;
        }

        double amount = Double.parseDouble(amountStr);

        // Step 3: Check positive
        if (amount <= 0) {
            return ERR_NON_POSITIVE_AMOUNT;
        }

        // Step 4: Check balance
        if (amount > balanceRef[0]) {
            return ERR_INSUFFICIENT_FUNDS;
        }

        balanceRef[0] -= amount;
        return SUCCESS;
    }

    public static void main(String[] args) {
        System.out.println("--- Benchmarking Exception-based vs Error-Code-based ATM withdrawal ---");
        int iterations = 100_000;
        double[] balance = new double[]{100_000_000.0};

        // Measure Error Code execution
        long start1 = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            withdrawWithReturnCode("card_reader.dat", "ACC1001", "10.0", balance);
        }
        long durationErrorCode = System.nanoTime() - start1;

        // Measure Exception execution (success path)
        long start2 = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            try {
                double amt = Double.parseDouble("10.0");
                if (amt <= 0) throw new IllegalArgumentException();
                if (amt > balance[0]) throw new InsufficientFundsException("Too high", balance[0], amt);
                balance[0] -= amt;
            } catch (Exception e) {
                // Not reached
            }
        }
        long durationExceptionSuccess = System.nanoTime() - start2;

        // Measure Exception execution (failure path - stack trace creation)
        long start3 = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            try {
                throw new InsufficientFundsException("Insufficient funds test", 100, 200);
            } catch (InsufficientFundsException e) {
                // caught
            }
        }
        long durationExceptionFailure = System.nanoTime() - start3;

        System.out.printf("Time for %d error-code checks: %.2f ms%n", iterations, durationErrorCode / 1e6);
        System.out.printf("Time for %d normal exception try-catch (no throw): %.2f ms%n", iterations, durationExceptionSuccess / 1e6);
        System.out.printf("Time for %d thrown/caught exceptions (stack fill): %.2f ms%n", iterations, durationExceptionFailure / 1e6);
    }
}
