/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 1: Encapsulation (Mobile Money Wallet) - test program
 */

/**
 * Creates two wallets and shows every rule of MoMoWallet working,
 * including the cases that should fail.
 */
public class WalletTest {

    public static void main(String[] args) {
        System.out.println("=== Question 1: Mobile Money Wallet (Encapsulation) ===");

        MoMoWallet ama = new MoMoWallet("Ama Mensah", "0241234567", "1234");
        MoMoWallet kofi = new MoMoWallet("Kofi Owusu", "0207654321", "4321");
        System.out.println("Created: " + ama);
        System.out.println("Created: " + kofi);

        System.out.println();
        System.out.println("--- Deposits ---");
        show("Ama deposits GHS 2000.00", ama.deposit(2000), true);
        show("Ama deposits GHS -50.00 (negative amount)", ama.deposit(-50), false);
        show("Ama deposits GHS 0.00 (zero amount)", ama.deposit(0), false);
        System.out.println("Ama now: " + ama);

        System.out.println();
        System.out.println("--- Withdrawals ---");
        show("Ama withdraws GHS 100.00 with the wrong PIN", ama.withdraw(100, "0000"), false);
        show("Ama withdraws GHS 300.00 with the correct PIN", ama.withdraw(300, "1234"), true);
        System.out.println("Ama now: " + ama);

        System.out.println();
        System.out.println("--- Transfers ---");
        show("Ama transfers GHS 500.00 to Kofi", ama.transfer(kofi, 500, "1234"), true);
        show("Ama transfers GHS 50.00 to a null wallet", ama.transfer(null, 50, "1234"), false);
        show("Ama transfers GHS 50.00 to her own wallet", ama.transfer(ama, 50, "1234"), false);
        System.out.println("Ama now: " + ama);
        System.out.println("Kofi now: " + kofi);

        System.out.println();
        System.out.println("--- Withdrawal larger than the balance ---");
        show("Kofi withdraws GHS 800.00 (balance is only 500.00)", kofi.withdraw(800, "4321"), false);

        System.out.println();
        System.out.println("--- Daily limit (GHS " + String.format("%.2f", MoMoWallet.DAILY_LIMIT) + ") ---");
        show("Kofi deposits GHS 10000.00", kofi.deposit(10000), true);
        show("Kofi withdraws GHS 4000.00 (4000.00 out today)", kofi.withdraw(4000, "4321"), true);
        show("Kofi withdraws GHS 1500.00 (would make 5500.00)", kofi.withdraw(1500, "4321"), false);
        show("Kofi withdraws GHS 1000.00 (exactly 5000.00)", kofi.withdraw(1000, "4321"), true);
        show("Kofi transfers GHS 100.00 to Ama (limit used up)", kofi.transfer(ama, 100, "4321"), false);
        System.out.println("Kofi now: " + kofi);

        System.out.println();
        System.out.println("--- PIN change ---");
        show("Ama changes PIN with the wrong old PIN", ama.changePin("9999", "5678"), false);
        show("Ama changes PIN to '12a4' (not 4 digits)", ama.changePin("1234", "12a4"), false);
        show("Ama changes PIN from 1234 to 5678", ama.changePin("1234", "5678"), true);
        show("Ama withdraws GHS 200.00 with the old PIN", ama.withdraw(200, "1234"), false);
        show("Ama withdraws GHS 200.00 with the new PIN", ama.withdraw(200, "5678"), true);

        System.out.println();
        System.out.println("--- Invalid wallet details are caught ---");
        tryToCreate("Yaw Boateng", "02441234", "1111");      // only 8 digits
        tryToCreate("Yaw Boateng", "2441234567", "1111");    // does not start with 0
        tryToCreate("Yaw Boateng", "0244123456", "12345");   // PIN has 5 digits

        System.out.println();
        System.out.println("--- Final wallets ---");
        System.out.println(ama + " | transactions: " + ama.getTransactionCount());
        System.out.println(kofi + " | transactions: " + kofi.getTransactionCount());
    }

    /** Prints what was tried, whether it worked, and what we expected. */
    private static void show(String action, boolean result, boolean expected) {
        String outcome = result ? "success" : "failed";
        String expectedOutcome = expected ? "success" : "failed";
        System.out.printf("%-52s -> %-7s (expected: %s)%n", action, outcome, expectedOutcome);
    }

    /** Tries to create a wallet and prints the error if the details are rejected. */
    private static void tryToCreate(String name, String phone, String pin) {
        try {
            MoMoWallet wallet = new MoMoWallet(name, phone, pin);
            System.out.println("Created (unexpected!): " + wallet);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught IllegalArgumentException: " + e.getMessage());
        }
    }
}
