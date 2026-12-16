/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 1: Encapsulation (Mobile Money Wallet)
 */

/**
 * A mobile money wallet. The balance and PIN are private, so code outside this
 * class can only change them through methods that check the rules first.
 */
public class MoMoWallet {

    /** The most that can be taken out of one wallet in a day (withdrawals and transfers). */
    public static final double DAILY_LIMIT = 5000.0;

    private String ownerName;
    private final String phoneNumber;
    private String pin;
    private double balance;
    private double withdrawnToday;
    private int transactionCount;

    /**
     * Creates a wallet with a balance of 0.
     *
     * @throws IllegalArgumentException if the phone number is not 10 digits starting
     *                                  with 0, or the PIN is not exactly 4 digits
     */
    public MoMoWallet(String ownerName, String phoneNumber, String pin) {
        if (!isValidPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException(
                    "Invalid phone number '" + phoneNumber + "': it must be 10 digits starting with 0");
        }
        if (!isValidPin(pin)) {
            throw new IllegalArgumentException("Invalid PIN: it must be exactly 4 digits");
        }
        this.ownerName = ownerName;
        this.phoneNumber = phoneNumber;
        this.pin = pin;
        this.balance = 0;
        this.withdrawnToday = 0;
        this.transactionCount = 0;
    }

    /** Adds money to the wallet. Returns false, and changes nothing, if the amount is 0 or less. */
    public boolean deposit(double amount) {
        if (!isPositiveAmount(amount)) {
            return false;
        }
        balance = roundToPesewas(balance + amount);
        transactionCount++;
        return true;
    }

    /**
     * Takes money out of the wallet. Fails if the PIN is wrong, the amount is 0 or less,
     * the amount is more than the balance, or it would take withdrawnToday above DAILY_LIMIT.
     */
    public boolean withdraw(double amount, String pin) {
        if (!this.pin.equals(pin)) {
            return false;
        }
        if (!isPositiveAmount(amount)) {
            return false;
        }
        if (amount > balance) {
            return false;
        }
        if (roundToPesewas(withdrawnToday + amount) > DAILY_LIMIT) {
            return false;
        }
        balance = roundToPesewas(balance - amount);
        withdrawnToday = roundToPesewas(withdrawnToday + amount);
        transactionCount++;
        return true;
    }

    /**
     * Sends money to another wallet using this wallet's withdraw() and the receiver's
     * deposit(), so all the withdraw rules (PIN, balance, daily limit) apply to transfers too.
     * Rejects a null receiver or a transfer to the same wallet.
     */
    public boolean transfer(MoMoWallet to, double amount, String pin) {
        if (to == null) {
            return false;
        }
        if (to == this || to.getPhoneNumber().equals(this.phoneNumber)) {
            return false;
        }
        if (!withdraw(amount, pin)) {
            return false;
        }
        // withdraw() succeeded, so the amount is a valid positive number and deposit() cannot fail.
        to.deposit(amount);
        return true;
    }

    /** Changes the PIN. Works only if the old PIN is correct and the new PIN is 4 digits. */
    public boolean changePin(String oldPin, String newPin) {
        if (!this.pin.equals(oldPin)) {
            return false;
        }
        if (!isValidPin(newPin)) {
            return false;
        }
        this.pin = newPin;
        return true;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public double getBalance() {
        return balance;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    /** Returns the phone number with the middle four digits hidden, e.g. 024****567. */
    public String getMaskedPhone() {
        return phoneNumber.substring(0, 3) + "****" + phoneNumber.substring(7);
    }

    /** For example: Ama Mensah (024****567): GHS 1200.00 */
    @Override
    public String toString() {
        return String.format("%s (%s): GHS %.2f", ownerName, getMaskedPhone(), balance);
    }

    // ----- private helpers: only this class can use them -----

    private static boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null && phoneNumber.matches("0\\d{9}");
    }

    private static boolean isValidPin(String pin) {
        return pin != null && pin.matches("\\d{4}");
    }

    /** True only for real numbers above 0 (rejects 0, negatives, NaN and infinity). */
    private static boolean isPositiveAmount(double amount) {
        return amount > 0 && Double.isFinite(amount);
    }

    /** Rounds to 2 decimal places (whole pesewas) so small double errors do not build up. */
    private static double roundToPesewas(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
