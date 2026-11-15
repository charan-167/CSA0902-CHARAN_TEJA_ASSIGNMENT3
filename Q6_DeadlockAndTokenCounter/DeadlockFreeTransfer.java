package Q6_DeadlockAndTokenCounter;

/**
 * Part A Deadlock Prevention:
 * Implements a strict lock-ordering hierarchy based on Account ID.
 * Regardless of transfer direction, every thread always acquires locks
 * in order of increasing ID: first min(id1, id2), then max(id1, id2).
 * This eliminates the Circular Wait condition entirely.
 */
public class DeadlockFreeTransfer {

    static class WalletAccount {
        private final int id;
        private double balance;

        public WalletAccount(int id, double balance) {
            this.id = id;
            this.balance = balance;
        }

        public int getId() { return id; }
        public double getBalance() { return balance; }

        public void debit(double amount) { this.balance -= amount; }
        public void credit(double amount) { this.balance += amount; }
    }

    public static void safeTransfer(WalletAccount from, WalletAccount to, double amount) {
        if (from.getId() == to.getId()) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }

        // Establish strict lock ordering: lock lower ID first
        WalletAccount firstLock = from.getId() < to.getId() ? from : to;
        WalletAccount secondLock = from.getId() < to.getId() ? to : from;

        synchronized (firstLock) {
            System.out.printf("[%s] Acquired first lock on Account %d%n",
                    Thread.currentThread().getName(), firstLock.getId());
            try { Thread.sleep(20); } catch (InterruptedException ignored) {}

            synchronized (secondLock) {
                System.out.printf("[%s] Acquired second lock on Account %d. Executing transfer of $%.2f%n",
                        Thread.currentThread().getName(), secondLock.getId(), amount);
                from.debit(amount);
                to.credit(amount);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("==========================================================");
        System.out.println("     PART A: DEADLOCK-FREE TRANSFERS (LOCK ORDERING)      ");
        System.out.println("==========================================================");

        WalletAccount accA = new WalletAccount(101, 1000.0);
        WalletAccount accB = new WalletAccount(102, 1000.0);

        // Thread 1 transfers A -> B
        Thread t1 = new Thread(() -> safeTransfer(accA, accB, 200.0), "SafeThread-1");
        // Thread 2 transfers B -> A simultaneously
        Thread t2 = new Thread(() -> safeTransfer(accB, accA, 150.0), "SafeThread-2");

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("\nTransfers completed successfully without deadlock!");
        System.out.printf("Account A final balance: $%.2f (Expected: $950.00)%n", accA.getBalance());
        System.out.printf("Account B final balance: $%.2f (Expected: $1050.00)%n", accB.getBalance());
    }
}
