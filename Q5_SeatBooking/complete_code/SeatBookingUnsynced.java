package Q5_SeatBooking.complete_code;

/**
 * Q5 Complete the Code: Unsynchronized version.
 * Run 10 times to capture and record race condition / double-booking anomalies.
 */
public class SeatBookingUnsynced {
    private final boolean[] booked;
    private int bookingsMade = 0;

    public SeatBookingUnsynced(int seats) {
        booked = new boolean[seats];
    }

    // Unsynchronized check-then-act flaw
    public boolean book(int seat) {
        if (!booked[seat]) {
            // Artificially widening the race window to expose interleaving
            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
            booked[seat] = true;
            bookingsMade++;
            return true;
        }
        return false;
    }

    public int getBookingsMade() {
        return bookingsMade;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Running Unsynchronized SeatBooking (10 runs) ---");
        for (int run = 1; run <= 10; run++) {
            SeatBookingUnsynced screen = new SeatBookingUnsynced(10);
            Thread[] users = new Thread[100];
            for (int i = 0; i < users.length; i++) {
                final int seat = i % 10;
                users[i] = new Thread(() -> screen.book(seat));
                users[i].start();
            }
            for (Thread t : users) t.join();
            System.out.printf("Run %2d: Seats sold: %d (Expected: 10, Double bookings: %d)%n",
                    run, screen.getBookingsMade(), screen.getBookingsMade() - 10);
        }
    }
}
