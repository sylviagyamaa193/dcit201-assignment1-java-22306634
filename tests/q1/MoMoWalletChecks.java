/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 1: Encapsulation - automated tests for MoMoWallet
 */

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Automated pass/fail tests for every MoMoWallet requirement. Run by run-tests.sh. */
public class MoMoWalletChecks {

    private static final String PIN = "1234";

    public static void main(String[] args) {
        constructorRules();
        depositRules();
        withdrawRules();
        dailyLimitRules();
        transferRules();
        changePinRules();
        gettersAndToString();
        encapsulationStructure();
        Check.finish();
    }

    private static MoMoWallet newWallet() {
        return new MoMoWallet("Ama Mensah", "0241234567", PIN);
    }

    private static void constructorRules() {
        Check.section("Constructor");
        MoMoWallet w = newWallet();
        Check.near("new wallet starts with balance 0", 0.0, w.getBalance());
        Check.equal("new wallet starts with 0 transactions", 0, w.getTransactionCount());
        Check.equal("owner name is stored", "Ama Mensah", w.getOwnerName());
        Check.equal("phone number is stored", "0241234567", w.getPhoneNumber());
        Check.noException("PIN with leading zeros (0000) is accepted",
                () -> new MoMoWallet("A", "0201234567", "0000"));

        String[] badPhones = {null, "", "024123456", "02412345678", "1241234567",
            "02412a4567", " 0241234567", "024 123 456", "+233241234567"};
        for (String phone : badPhones) {
            Check.throwsException("rejects phone number <" + phone + ">", IllegalArgumentException.class,
                    () -> new MoMoWallet("A", phone, PIN));
        }
        String[] badPins = {null, "", "123", "12345", "12a4", " 123", "abcd"};
        for (String pin : badPins) {
            Check.throwsException("rejects PIN <" + pin + ">", IllegalArgumentException.class,
                    () -> new MoMoWallet("A", "0241234567", pin));
        }
    }

    private static void depositRules() {
        Check.section("deposit()");
        MoMoWallet w = newWallet();
        Check.isTrue("deposit of 100 succeeds", w.deposit(100));
        Check.near("balance is 100 after deposit", 100.0, w.getBalance());
        Check.equal("successful deposit counts as 1 transaction", 1, w.getTransactionCount());

        Check.isFalse("deposit of 0 is rejected", w.deposit(0));
        Check.isFalse("negative deposit is rejected", w.deposit(-50));
        Check.isFalse("NaN deposit is rejected", w.deposit(Double.NaN));
        Check.isFalse("infinite deposit is rejected", w.deposit(Double.POSITIVE_INFINITY));
        Check.near("rejected deposits leave balance unchanged", 100.0, w.getBalance());
        Check.equal("rejected deposits are not counted", 1, w.getTransactionCount());

        Check.isTrue("deposit of 0.01 succeeds", w.deposit(0.01));
        Check.near("balance is 100.01", 100.01, w.getBalance());
    }

    private static void withdrawRules() {
        Check.section("withdraw()");
        MoMoWallet w = newWallet();
        w.deposit(1000);

        Check.isFalse("wrong PIN fails", w.withdraw(100, "9999"));
        Check.isFalse("null PIN fails", w.withdraw(100, null));
        Check.isFalse("amount 0 fails", w.withdraw(0, PIN));
        Check.isFalse("negative amount fails", w.withdraw(-10, PIN));
        Check.isFalse("NaN amount fails", w.withdraw(Double.NaN, PIN));
        Check.isFalse("amount above balance fails", w.withdraw(1000.01, PIN));
        Check.near("failed withdrawals leave balance unchanged", 1000.0, w.getBalance());
        Check.equal("failed withdrawals are not counted", 1, w.getTransactionCount());

        Check.isTrue("valid withdrawal succeeds", w.withdraw(250.50, PIN));
        Check.near("balance drops by 250.50", 749.50, w.getBalance());
        Check.equal("successful withdrawal counts as a transaction", 2, w.getTransactionCount());

        Check.isTrue("withdrawing the exact balance succeeds", w.withdraw(749.50, PIN));
        Check.near("balance is then 0", 0.0, w.getBalance());

        MoMoWallet r = newWallet();
        r.deposit(0.3);
        Check.isTrue("withdraw 0.10 from 0.30 succeeds", r.withdraw(0.1, PIN));
        Check.isTrue("then withdraw 0.20 succeeds (no floating-point false rejection)", r.withdraw(0.2, PIN));
        Check.near("balance is exactly 0 afterwards", 0.0, r.getBalance());
    }

    private static void dailyLimitRules() {
        Check.section("Daily limit");
        Check.near("DAILY_LIMIT is 5000.0", 5000.0, MoMoWallet.DAILY_LIMIT);

        MoMoWallet w = newWallet();
        w.deposit(20000);
        Check.isFalse("single withdrawal of 5000.01 fails", w.withdraw(5000.01, PIN));
        Check.isTrue("withdrawal of 4999.99 succeeds", w.withdraw(4999.99, PIN));
        Check.isTrue("0.01 more (exactly 5000.00 today) succeeds", w.withdraw(0.01, PIN));
        Check.isFalse("any further withdrawal fails", w.withdraw(0.01, PIN));
        Check.near("balance reflects only successful withdrawals", 15000.0, w.getBalance());

        MoMoWallet v = newWallet();
        v.deposit(10000);
        Check.isFalse("6000 fails (over limit)", v.withdraw(6000, PIN));
        Check.isTrue("a failed attempt does not use up the limit (5000 still works)", v.withdraw(5000, PIN));
    }

    private static void transferRules() {
        Check.section("transfer()");
        MoMoWallet a = newWallet();
        MoMoWallet b = new MoMoWallet("Kofi Owusu", "0207654321", "4321");
        a.deposit(2000);

        Check.isTrue("valid transfer succeeds", a.transfer(b, 500, PIN));
        Check.near("sender balance drops", 1500.0, a.getBalance());
        Check.near("receiver balance rises", 500.0, b.getBalance());
        Check.equal("sender: deposit + transfer = 2 transactions", 2, a.getTransactionCount());
        Check.equal("receiver: transfer counts as 1 transaction (via deposit)", 1, b.getTransactionCount());

        Check.isFalse("null receiver is rejected", a.transfer(null, 100, PIN));
        Check.isFalse("transfer to the same wallet object is rejected", a.transfer(a, 100, PIN));
        MoMoWallet samePhone = new MoMoWallet("Ama Again", "0241234567", "1111");
        Check.isFalse("transfer to another object with the same phone number is rejected",
                a.transfer(samePhone, 100, PIN));
        Check.isFalse("wrong PIN is rejected", a.transfer(b, 100, "0000"));
        Check.isFalse("amount above balance is rejected", a.transfer(b, 1500.01, PIN));
        Check.isFalse("zero amount is rejected", a.transfer(b, 0, PIN));
        Check.isFalse("negative amount is rejected", a.transfer(b, -5, PIN));
        Check.near("failed transfers leave sender unchanged", 1500.0, a.getBalance());
        Check.near("failed transfers leave receiver unchanged", 500.0, b.getBalance());
        Check.near("failed transfers leave the same-phone wallet unchanged", 0.0, samePhone.getBalance());
        Check.equal("failed transfers are not counted (sender)", 2, a.getTransactionCount());
        Check.equal("failed transfers are not counted (receiver)", 1, b.getTransactionCount());

        MoMoWallet c = newWallet();
        MoMoWallet d = new MoMoWallet("Esi", "0551112222", "2222");
        c.deposit(20000);
        Check.isTrue("transfer of 5000 succeeds", c.transfer(d, 5000, PIN));
        Check.isFalse("transfers count towards the daily limit (withdraw 1 then fails)", c.withdraw(1, PIN));

        MoMoWallet e = newWallet();
        e.deposit(20000);
        e.withdraw(3000, PIN);
        Check.isFalse("withdraw 3000 then transfer 2500 fails (5500 > limit)", e.transfer(d, 2500, PIN));
        Check.isTrue("receiving money does not use the receiver's limit", d.withdraw(5000, "2222"));
    }

    private static void changePinRules() {
        Check.section("changePin()");
        MoMoWallet w = newWallet();
        w.deposit(1000);
        Check.isFalse("wrong old PIN fails", w.changePin("0000", "5678"));
        Check.isFalse("null old PIN fails", w.changePin(null, "5678"));
        Check.isFalse("new PIN with 5 digits fails", w.changePin(PIN, "12345"));
        Check.isFalse("new PIN with letters fails", w.changePin(PIN, "12a4"));
        Check.isFalse("null new PIN fails", w.changePin(PIN, null));
        Check.isTrue("old PIN still works after failed changes", w.withdraw(10, PIN));

        Check.isTrue("correct old PIN and valid new PIN succeeds", w.changePin(PIN, "5678"));
        Check.isFalse("old PIN no longer works", w.withdraw(10, PIN));
        Check.isTrue("new PIN works", w.withdraw(10, "5678"));
        Check.equal("changing the PIN is not a transaction", 3, w.getTransactionCount());
    }

    private static void gettersAndToString() {
        Check.section("Getters and toString()");
        MoMoWallet w = newWallet();
        Check.equal("masked phone hides the middle 4 digits", "024****567", w.getMaskedPhone());
        w.deposit(1200);
        Check.equal("toString matches the brief's example", "Ama Mensah (024****567): GHS 1200.00", w.toString());
        MoMoWallet x = new MoMoWallet("Kwesi", "0509876543", "4444");
        x.deposit(10.5);
        Check.equal("toString always shows 2 decimal places", "Kwesi (050****543): GHS 10.50", x.toString());
    }

    private static void encapsulationStructure() {
        Check.section("Encapsulation (checked with reflection)");
        Class<MoMoWallet> type = MoMoWallet.class;

        Check.isFalse("there is no setBalance() method", hasMethodNamed(type, "setBalance"));
        Check.isFalse("there is no getPin() method", hasMethodNamed(type, "getPin"));
        Check.isFalse("there are no public setters at all", hasPublicMethodStartingWith(type, "set"));

        String[] fields = {"ownerName", "phoneNumber", "pin", "balance", "withdrawnToday", "transactionCount"};
        for (String name : fields) {
            Field f = findField(type, name);
            Check.isTrue("field " + name + " exists", f != null);
            Check.isTrue("field " + name + " is private", f != null && Modifier.isPrivate(f.getModifiers()));
        }
        Field phone = findField(type, "phoneNumber");
        Check.isTrue("phoneNumber is final", phone != null && Modifier.isFinal(phone.getModifiers()));

        Field limit = findField(type, "DAILY_LIMIT");
        int m = limit == null ? 0 : limit.getModifiers();
        Check.isTrue("DAILY_LIMIT is public static final",
                Modifier.isPublic(m) && Modifier.isStatic(m) && Modifier.isFinal(m));
        Check.isTrue("DAILY_LIMIT is a double", limit != null && limit.getType() == double.class);

        int publicFields = 0;
        for (Field f : type.getDeclaredFields()) {
            if (Modifier.isPublic(f.getModifiers())) {
                publicFields++;
            }
        }
        Check.equal("DAILY_LIMIT is the only public field", 1, publicFields);

        Check.isTrue("deposit(double) returns boolean", returns(type, "deposit", boolean.class, double.class));
        Check.isTrue("withdraw(double, String) returns boolean",
                returns(type, "withdraw", boolean.class, double.class, String.class));
        Check.isTrue("transfer(MoMoWallet, double, String) returns boolean",
                returns(type, "transfer", boolean.class, MoMoWallet.class, double.class, String.class));
        Check.isTrue("changePin(String, String) returns boolean",
                returns(type, "changePin", boolean.class, String.class, String.class));
    }

    // ----- reflection helpers -----

    private static boolean hasMethodNamed(Class<?> type, String name) {
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPublicMethodStartingWith(Class<?> type, String prefix) {
        for (Method method : type.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers()) && method.getName().startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static Field findField(Class<?> type, String name) {
        try {
            return type.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    private static boolean returns(Class<?> type, String name, Class<?> returnType, Class<?>... params) {
        try {
            Method method = type.getMethod(name, params);
            return method.getReturnType() == returnType;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
