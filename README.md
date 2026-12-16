# DCIT 201 Assignment 1 — Object-Oriented Programming Principles in Java

- **Name:** Silvia Gyamaa Amoah
- **Student ID:** 22306634
- **Repository:** https://github.com/sylviagyamaa193/dcit201-assignment1-java-22306634

Four questions, one per OOP principle, each in its own folder with its own test program:

| Folder | Principle | Test program |
|---|---|---|
| [q1-encapsulation](q1-encapsulation) | Encapsulation (Mobile Money Wallet) | `WalletTest` |
| [q2-inheritance](q2-inheritance) | Inheritance (Transport Fares) | `VehicleTest` |
| [q3-polymorphism](q3-polymorphism) | Polymorphism (Staff Payroll) | `PayrollTest` |
| [q4-abstraction](q4-abstraction) | Abstraction (Student Notification Service) | `NotificationTest` |

## How to run each question

You need **Java 16 or newer** (Question 3 uses pattern matching for `instanceof`). The code was tested with
OpenJDK 21 and also compiles for Java 17. From the repository folder:

```bash
cd q1-encapsulation && javac *.java && java WalletTest && cd ..
cd q2-inheritance   && javac *.java && java VehicleTest && cd ..
cd q3-polymorphism  && javac *.java && java PayrollTest && cd ..
cd q4-abstraction   && javac *.java && java NotificationTest && cd ..
```

No package statements are used, so each folder compiles and runs on its own. `.gitignore` contains `*.class`.

### Automated tests (extra)

`./run-tests.sh` compiles every folder on its own (with warnings treated as errors), compares each test
program's output with the expected output, runs 337 automated pass/fail checks in [tests/](tests),
and confirms that the code which *should not* compile really does not. See
[docs/05-testing.md](docs/05-testing.md). Explanations of each concept as implemented are in [docs/](docs).

---

## Question 1: Encapsulation (Mobile Money Wallet)

### Output of `java WalletTest`

```
=== Question 1: Mobile Money Wallet (Encapsulation) ===
Created: Ama Mensah (024****567): GHS 0.00
Created: Kofi Owusu (020****321): GHS 0.00

--- Deposits ---
Ama deposits GHS 2000.00                             -> success (expected: success)
Ama deposits GHS -50.00 (negative amount)            -> failed  (expected: failed)
Ama deposits GHS 0.00 (zero amount)                  -> failed  (expected: failed)
Ama now: Ama Mensah (024****567): GHS 2000.00

--- Withdrawals ---
Ama withdraws GHS 100.00 with the wrong PIN          -> failed  (expected: failed)
Ama withdraws GHS 300.00 with the correct PIN        -> success (expected: success)
Ama now: Ama Mensah (024****567): GHS 1700.00

--- Transfers ---
Ama transfers GHS 500.00 to Kofi                     -> success (expected: success)
Ama transfers GHS 50.00 to a null wallet             -> failed  (expected: failed)
Ama transfers GHS 50.00 to her own wallet            -> failed  (expected: failed)
Ama now: Ama Mensah (024****567): GHS 1200.00
Kofi now: Kofi Owusu (020****321): GHS 500.00

--- Withdrawal larger than the balance ---
Kofi withdraws GHS 800.00 (balance is only 500.00)   -> failed  (expected: failed)

--- Daily limit (GHS 5000.00) ---
Kofi deposits GHS 10000.00                           -> success (expected: success)
Kofi withdraws GHS 4000.00 (4000.00 out today)       -> success (expected: success)
Kofi withdraws GHS 1500.00 (would make 5500.00)      -> failed  (expected: failed)
Kofi withdraws GHS 1000.00 (exactly 5000.00)         -> success (expected: success)
Kofi transfers GHS 100.00 to Ama (limit used up)     -> failed  (expected: failed)
Kofi now: Kofi Owusu (020****321): GHS 5500.00

--- PIN change ---
Ama changes PIN with the wrong old PIN               -> failed  (expected: failed)
Ama changes PIN to '12a4' (not 4 digits)             -> failed  (expected: failed)
Ama changes PIN from 1234 to 5678                    -> success (expected: success)
Ama withdraws GHS 200.00 with the old PIN            -> failed  (expected: failed)
Ama withdraws GHS 200.00 with the new PIN            -> success (expected: success)

--- Invalid wallet details are caught ---
Caught IllegalArgumentException: Invalid phone number '02441234': it must be 10 digits starting with 0
Caught IllegalArgumentException: Invalid phone number '2441234567': it must be 10 digits starting with 0
Caught IllegalArgumentException: Invalid PIN: it must be exactly 4 digits

--- Final wallets ---
Ama Mensah (024****567): GHS 1000.00 | transactions: 4
Kofi Owusu (020****321): GHS 5500.00 | transactions: 4
```

### Why there is no `setBalance()` and no `getPin()`, and what could go wrong if `balance` were public

**No `setBalance()`.** The balance must only change because of a real, checked event: a deposit, a
withdrawal or a transfer. Each of those methods checks the rules first (amount above 0, correct PIN, enough
money, daily limit) and records a transaction. A `setBalance()` method would let any code put any number in
the wallet, creating or destroying money without a PIN, without the daily limit and without a transaction
record, so the private field would protect nothing.

**No `getPin()`.** The PIN is a secret that proves the owner is the one asking. The wallet only needs to
*compare* a PIN it is given with the stored one (`this.pin.equals(pin)`); it never needs to hand the PIN
out. A `getPin()` would let any other code read the secret and then use it to withdraw or transfer money.

**If `balance` were public**, any code could write `wallet.balance = 1000000;` or `wallet.balance = -500;`.
Money could appear or disappear with no deposit, no withdrawal and no PIN; the balance could become
negative; the daily limit and the transaction count would be bypassed, so the records would no longer match
the money; and a bug anywhere in the program could silently corrupt a balance with no single place to find
it. Making the field private forces every change through methods that enforce the rules — the compiler
even refuses `wallet.balance = 1000000;` with `error: balance has private access in MoMoWallet`.

---

## Question 2: Inheritance (Transport Fares)

### Output of `java VehicleTest`

```
=== Question 2: Transport Fares (Inheritance) ===
Rate per km (Vehicle default): GHS 1.50

Trotro
  Reg: GR-1234-24 | Capacity: 15 | Route: Madina - 37 Station
  Fare for 20 km: GHS 21.00

Taxi
  Reg: GT-5678-23 | Capacity: 4 | A/C: Yes
  Fare for 20 km: GHS 48.00

IntercityBus
  Reg: AS-2468-22 | Capacity: 50 | Company: Kumasi Express
  Fare for 20 km: GHS 50.00

VipBus
  Reg: GW-1357-21 | Capacity: 40 | Company: Royal Coach | Wi-Fi: Yes
  Fare for 20 km: GHS 75.00

--- Extra: the same taxi rule without A/C (no 20% increase) ---
Taxi
  Reg: GE-9999-24 | Capacity: 4 | A/C: No
  Fare for 20 km: GHS 40.00
```

### Class hierarchy

```
                 Vehicle
   (registrationNumber, capacity, baseFare,
    RATE_PER_KM, calculateFare, getDetails)
        /            |              \
     Trotro         Taxi         IntercityBus
    (+route)    (+airConditioned)  (+company)
                                       |
                                     VipBus
                                   (+hasWifi)
```

### Trying to override `getRegistrationNumber()` in `Taxi`

I added this method to `Taxi`:

```java
@Override
public String getRegistrationNumber() {
    return "TAXI-" + super.getRegistrationNumber();
}
```

and ran `javac *.java`. The compiler error was:

```
Taxi.java:25: error: getRegistrationNumber() in Taxi cannot override getRegistrationNumber() in Vehicle
    public String getRegistrationNumber() {
                  ^
  overridden method is final
1 error
```

**Explanation.** In `Vehicle`, `getRegistrationNumber()` is declared `public final`. A `final` method cannot
be overridden by any subclass, so the compiler rejects `Taxi`'s version ("overridden method is final") before
the program can run. This is deliberate: a registration number identifies a vehicle legally, so whatever
kind of vehicle you have, `getRegistrationNumber()` must always return the real value stored in `Vehicle`.
No subclass can change or disguise it. Subclasses can still *call* the method; they just cannot replace it.

---

## Question 3: Polymorphism (Staff Payroll)

### Output of `java PayrollTest`

```
=== Question 3: Staff Payroll (Polymorphism) ===

--- Staff (toString uses each object's own getRole() and calculatePay()) ---
[S001] Akosua Asante | Salaried | Pay: GHS 4500.00
[H002] Yaw Darko | Hourly | Pay: GHS 4375.00
[C003] Efua Ansah | Commission | Pay: GHS 3500.00
[I004] Kwame Boateng | Intern | Pay: GHS 1200.00

Total payroll: GHS 13575.00

--- Bonus for Yaw Darko (overloaded calculateBonus) ---
calculateBonus(e)      [default 10%]: GHS 437.50
calculateBonus(e, 15)  [15%]:         GHS 656.25

--- describe() for every employee (pattern matching with instanceof) ---
Akosua Asante is on a fixed amount of GHS 4500.00 per month.
Yaw Darko worked 170.0 hours this month.
Efua Ansah sold GHS 30000.00 worth of goods this month.
Kwame Boateng is on a fixed amount of GHS 1200.00 per month.
```

### Compile-time and run-time polymorphism in this code

**Compile-time polymorphism (method overloading)** is shown by the two `Payroll.calculateBonus` methods:
`calculateBonus(Employee e)` and `calculateBonus(Employee e, double percent)`. They have the same name but
different parameter lists. When I write `Payroll.calculateBonus(chosen)` or
`Payroll.calculateBonus(chosen, 15)`, the **compiler** decides which method to call from the number and
types of the arguments, before the program runs.

**Run-time polymorphism (method overriding with dynamic dispatch)** is shown by:

- `calculatePay()`, overridden in `HourlyEmployee` and `CommissionEmployee`;
- `getRole()`, overridden in `HourlyEmployee`, `CommissionEmployee` and `Intern`;
- `Payroll.totalPayroll(Employee[] staff)`, which calls `e.calculatePay()` on each element;
- `Employee.toString()`, which calls `getRole()` and `calculatePay()`, so printing any employee uses that
  object's own versions;
- `CommissionEmployee.calculatePay()`, which builds on the parent's version with `super.calculatePay()`.

In each case the version that runs is chosen **while the program runs**, from the actual object.

### Why each employee prints the correct role even though the array type is `Employee[]`

The array's type decides only *which methods may be called* (any method declared in `Employee`, such as
`getRole()`). It does not decide *which version runs*. Each object remembers the class it was created from:
`new Intern(...)` is still an `Intern` when it is stored in an `Employee[]` slot. When `getRole()` is called,
the JVM uses dynamic method dispatch: it looks at the object's real class and runs the most specific version
of the method, searching up the hierarchy only if that class does not override it. So the `Intern` object
runs `Intern.getRole()` and returns `"Intern"`, the `HourlyEmployee` returns `"Hourly"`, and the plain
`Employee` returns `"Salaried"`. Because `toString()` calls `getRole()` and `calculatePay()` instead of
reading fields, the same `toString()` code prints the right role and pay for every object.

---

## Question 4: Abstraction (Student Notification Service)

### Output of `java NotificationTest`

```
=== Question 4: Student Notification Service (Abstraction) ===
The long SMS has 226 characters (more than 160).

--- sendAll() ---
SENT [SMS] to 0241234567: "Your DCIT 201 assignment is du..." | Cost: GHS 0.05
SENT [SMS] to 0551234567: "Dear student, the DCIT 201 mid..." | Cost: GHS 0.10
SENT [Email] to ama.mensah@st.ug.edu.gh: "Lecture notes for week 5 are n..." | Cost: GHS 0.00
SENT [Push] to tok_9f8e7d6c5b: "Room change: DCIT 201 is now i..." | Cost: GHS 0.00
FAILED [SMS] invalid recipient: 24123
FAILED [Email] invalid recipient: kofi.st.ug.edu.gh
FAILED [Push] invalid recipient: tok_123
Total cost of valid notifications: GHS 0.15

--- scheduleAll("2026-12-20 08:00") (valid and Schedulable only) ---
SMS to 0241234567 scheduled for 2026-12-20 08:00
SMS to 0551234567 scheduled for 2026-12-20 08:00
Email to ama.mensah@st.ug.edu.gh scheduled for 2026-12-20 08:00
3 notifications scheduled (push notifications are not Schedulable).
```

### Trying `new Notification(...)` in `main`

I added `Notification test = new Notification("0241234567", "Hello");` to `main` and ran `javac *.java`.
The compiler error was:

```
NotificationTest.java:14: error: Notification is abstract; cannot be instantiated
        Notification test = new Notification("0241234567", "Hello");
                            ^
1 error
```

**Explanation.** `Notification` is declared `abstract`. It is an incomplete class: `getChannel()`,
`isValidRecipient()` and `getCost()` have no bodies. If Java allowed `new Notification(...)`, calling
`send()` on it would call methods that do not exist, so the compiler forbids creating an object of an
abstract class. You can only create objects of concrete subclasses (`SmsNotification`, `EmailNotification`,
`PushNotification`) that implement every abstract method. `Notification` can still be used as a variable or
list type, which is exactly what `NotificationService` does with its `List<Notification>`.

### Why `Notification` is an abstract class while `Schedulable` is an interface

`Notification` is an **abstract class** because all notifications share *state and behaviour*: the private
`recipient` and `message` fields, a constructor that sets them, getters, and the complete `send()` method,
which is `final` so every channel sends the same way. Only a class can have instance fields, constructors
and `final` methods. Every subclass also truly *is a* notification, so a single parent class fits.

`Schedulable` is an **interface** because it describes an optional *capability*, not what something is.
SMS and email can be scheduled; push notifications cannot. It has no state, only the promise
`String schedule(String dateTime)`. A Java class can extend only one class but implement many interfaces,
so `SmsNotification` can be a `Notification` *and* `Schedulable`, while `PushNotification` is a
`Notification` without being `Schedulable`. If `schedule()` were put in `Notification`, every channel —
including push — would be forced to support it. As an interface it could also be implemented by classes that
are not notifications at all.

---

## Statement on the use of AI tools

AI assistance was used for repository maintenance, including filling in project details and updating
documentation. This statement does not attribute authorship of the original project code.


---

## Project layout

```
q1-encapsulation/   MoMoWallet, WalletTest
q2-inheritance/     Vehicle, Trotro, Taxi, IntercityBus, VipBus, VehicleTest
q3-polymorphism/    Employee, HourlyEmployee, CommissionEmployee, Intern, Payroll, PayrollTest
q4-abstraction/     Notification, Schedulable, SmsNotification, EmailNotification,
                    PushNotification, NotificationService, NotificationTest
tests/              automated checks, compile-error fixtures, expected outputs
docs/               explanation of each concept as implemented, testing, design decisions, manual steps
scripts/            fill-in-details.sh (puts your name / ID / username into every file)
run-tests.sh        runs every check
```
