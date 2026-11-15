package Q1_AtmSimulation;

/**
 * Custom checked exception thrown when a user requests an amount greater than the current balance.
 */
public class InsufficientFundsException extends Exception {
    private final double balance;
    private final double requestedAmount;

    public InsufficientFundsException(String message, double balance, double requestedAmount) {
        super(message);
        this.balance = balance;
        this.requestedAmount = requestedAmount;
    }

    public double getBalance() {
        return balance;
    }

    public double getRequestedAmount() {
        return requestedAmount;
    }
}
