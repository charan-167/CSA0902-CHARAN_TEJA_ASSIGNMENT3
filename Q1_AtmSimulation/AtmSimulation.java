package Q1_AtmSimulation;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Map;
import java.util.Scanner;

/**
 * Q1: ATM Simulation demonstrating try, multi-catch, and finally.
 */
public class AtmSimulation {
    private static final Map<String, Double> ACCOUNTS = new HashMap<>();

    static {
        ACCOUNTS.put("ACC1001", 5000.0);
        ACCOUNTS.put("ACC1002", 1200.0);
        ACCOUNTS.put("ACC1003", 250.0);
    }

    public static void verifyCardReader(String cardReaderConfigPath) throws FileNotFoundException {
        File file = new File(cardReaderConfigPath);
        if (!file.exists()) {
            throw new FileNotFoundException("Card reader configuration file missing at: " + cardReaderConfigPath);
        }
    }

    public static void processWithdrawal(String cardFile, String accountNumber, String amountInput)
            throws InsufficientFundsException, FileNotFoundException {
        System.out.println("\n[ATM] Starting withdrawal session for Account: " + accountNumber);
        boolean sessionOpen = false;

        try {
            // Check 1: Card reader hardware verification (Checked Exception)
            verifyCardReader(cardFile);
            sessionOpen = true;
            System.out.println("[ATM] Card reader active. Card verified.");

            // Check 2: Parse withdrawal amount (Unchecked: NumberFormatException)
            double amount;
            try {
                amount = Double.parseDouble(amountInput);
            } catch (NumberFormatException nfe) {
                throw new NumberFormatException("Invalid amount format '" + amountInput + "'. Numbers expected.");
            }

            // Check 3: Check for non-positive amount (Unchecked: IllegalArgumentException)
            if (amount <= 0) {
                throw new IllegalArgumentException("Withdrawal amount must be strictly positive. Entered: " + amount);
            }

            // Check 4: Check account existence (Unchecked: IllegalArgumentException)
            if (!ACCOUNTS.containsKey(accountNumber)) {
                throw new IllegalArgumentException("Account " + accountNumber + " does not exist in bank database.");
            }

            // Check 5: Check account balance (Checked: InsufficientFundsException)
            double currentBalance = ACCOUNTS.get(accountNumber);
            if (amount > currentBalance) {
                throw new InsufficientFundsException("Insufficient balance for withdrawal.", currentBalance, amount);
            }

            // Successful withdrawal
            double newBalance = currentBalance - amount;
            ACCOUNTS.put(accountNumber, newBalance);
            System.out.printf("[ATM] SUCCESS: Dispensed cash: $%.2f. Remaining balance: $%.2f%n", amount, newBalance);

        } catch (InsufficientFundsException ife) {
            System.err.printf("[CATCH - InsufficientFundsException] %s Available: $%.2f, Requested: $%.2f%n",
                    ife.getMessage(), ife.getBalance(), ife.getRequestedAmount());
        } catch (NumberFormatException | InputMismatchException formatEx) {
            // Multi-catch demonstration
            System.err.println("[CATCH - Multi-Catch (NumberFormatException | InputMismatchException)] Input error: "
                    + formatEx.getMessage());
        } catch (IllegalArgumentException iae) {
            System.err.println("[CATCH - IllegalArgumentException] Business logic violation: " + iae.getMessage());
        } catch (FileNotFoundException fnfe) {
            System.err.println("[CATCH - FileNotFoundException] Hardware failure: " + fnfe.getMessage());
        } finally {
            // Guarantees card ejection and session cleanup under ALL execution paths
            System.out.println("[FINALLY] Session clean-up: Card ejected. Hardware channel locked. Session closed: "
                    + (sessionOpen ? "normal shutdown" : "aborted before session activation"));
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("         BANK ATM SIMULATION TEST SUITE           ");
        System.out.println("==================================================");

        // Prepare existing dummy card file for tests
        File validCardFile = new File("card_reader.dat");
        try {
            if (!validCardFile.exists()) {
                validCardFile.createNewFile();
            }
        } catch (Exception ignored) {}

        String validCard = "card_reader.dat";
        String missingCard = "missing_card_hardware.dat";

        // Test 1: Successful withdrawal
        System.out.println("\n--- TEST CASE 1: Valid Withdrawal ---");
        try {
            processWithdrawal(validCard, "ACC1001", "1500");
        } catch (Exception e) {
            System.err.println("Unexpected failure: " + e);
        }

        // Test 2: Input with letters instead of numbers (NumberFormatException)
        System.out.println("\n--- TEST CASE 2: Letters Entered Instead of Amount ---");
        try {
            processWithdrawal(validCard, "ACC1001", "five_hundred");
        } catch (Exception e) {
            System.err.println("Unexpected failure: " + e);
        }

        // Test 3: Negative amount entered (IllegalArgumentException)
        System.out.println("\n--- TEST CASE 3: Negative Amount Entered ---");
        try {
            processWithdrawal(validCard, "ACC1001", "-200");
        } catch (Exception e) {
            System.err.println("Unexpected failure: " + e);
        }

        // Test 4: Amount greater than balance (InsufficientFundsException)
        System.out.println("\n--- TEST CASE 4: Amount Exceeds Balance ---");
        try {
            processWithdrawal(validCard, "ACC1002", "8000");
        } catch (Exception e) {
            System.err.println("Unexpected failure: " + e);
        }

        // Test 5: Missing card reader file (FileNotFoundException)
        System.out.println("\n--- TEST CASE 5: Missing Card-Reader File ---");
        try {
            processWithdrawal(missingCard, "ACC1001", "500");
        } catch (Exception e) {
            System.err.println("Unexpected failure: " + e);
        }

        // Clean up dummy card file
        if (validCardFile.exists()) {
            validCardFile.delete();
        }
    }
}
