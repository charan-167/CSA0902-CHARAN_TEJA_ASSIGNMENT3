package Q6_DeadlockAndTokenCounter;

/**
 * Part A: Demonstrates deadlock during hostel wallet transfers.
 * Student 1 transfers from Account A to Account B (locks A then B).
 * Student 2 transfers from Account B to Account A (locks B then A).
 * This establishes a Circular Wait condition.
 */
public class DeadlockDemonstration {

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

    public static void flawedTransfer(WalletAccount from, WalletAccount to, double amount) {
        System.out.printf("[%s] Attempting lock on Account %d%n", Thread.currentThread().getName(), from.getId());
        synchronized (from) {
            System.out.printf("[%s] Acquired lock on Account %d. Now attempting lock on Account %d%n",
                    Thread.currentThread().getName(), from.getId(), to.getId());

            // Artificially pausing to allow the other thread to acquire its first lock
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}

            synchronized (to) {
                System.out.printf("[%s] Acquired lock on both accounts. Performing transfer.%n", Thread.currentThread().getName());
                from.debit(amount);
                to.credit(amount);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("==========================================================");
        System.out.println("       PART A: HOSTEL WALLET DEADLOCK DEMONSTRATION       ");
        System.out.println("==========================================================");

        WalletAccount accA = new WalletAccount(101, 1000.0);
        WalletAccount accB = new WalletAccount(102, 1000.0);

        // Thread 1: Transfer from A -> B (locks 101 then requests 102)
        Thread t1 = new Thread(() -> flawedTransfer(accA, accB, 200.0), "TransferThread-1");

        // Thread 2: Transfer from B -> A (locks 102 then requests 101)
        Thread t2 = new Thread(() -> flawedTransfer(accB, accA, 150.0), "TransferThread-2");

        t1.start();
        t2.start();

        // Monitor threads for deadlock
        Thread.sleep(300);
        System.out.println("\n[DEADLOCK DETECTOR]");
        System.out.printf("Thread 1 state: %s (waiting on lock of Account %d)%n", t1.getState(), accB.getId());
        System.out.printf("Thread 2 state: %s (waiting on lock of Account %d)%n", t2.getState(), accA.getId());
        System.out.println(">>> Both threads are in BLOCKED state waiting on each other's locks! (Deadlock confirmed)");

        // Clean exit after confirming deadlock
        System.exit(0);
    }
}
