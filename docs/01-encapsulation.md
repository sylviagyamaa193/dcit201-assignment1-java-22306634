# Encapsulation — Question 1 (Mobile Money Wallet)

Files: [MoMoWallet.java](../q1-encapsulation/MoMoWallet.java), [WalletTest.java](../q1-encapsulation/WalletTest.java)

## The idea in one paragraph

Encapsulation means an object **keeps its data private and only lets the outside world change it through
methods that check the rules**. The data and the rules that protect it live together in one class. Code
outside the class cannot put the object into a bad state (a negative balance, a 7-digit PIN) because it
never touches the data directly.

In Java the tools for this are:

| Tool | What it does in `MoMoWallet` |
|---|---|
| `private` fields | `ownerName`, `phoneNumber`, `pin`, `balance`, `withdrawnToday`, `transactionCount` can only be read or written by code inside `MoMoWallet`. |
| `public` methods | `deposit`, `withdraw`, `transfer`, `changePin` are the only ways to change the wallet, and each checks the rules first. |
| Getters, no setters | `getBalance()` lets you *see* the balance; there is no `setBalance()` to *set* it. |
| `final` | `phoneNumber` is set once in the constructor and can never change. `DAILY_LIMIT` is a constant. |
| Constructor validation | A wallet cannot even be created with a bad phone number or PIN. |

## Requirement by requirement

### Fields and constant

```java
public static final double DAILY_LIMIT = 5000.0;

private String ownerName;
private final String phoneNumber;
private String pin;
private double balance;
private double withdrawnToday;
private int transactionCount;
```

- `public static final` = visible to everyone (`public`), one copy shared by all wallets (`static`), and
  cannot be changed (`final`). It is safe to make a constant public because nobody can change it.
- `private final String phoneNumber` — `final` means it must be given a value exactly once (in the
  constructor) and can never be reassigned. A wallet keeps its number for life.
- `ownerName` is private but not final: the brief only marks `phoneNumber` as final.

### Constructor

```java
public MoMoWallet(String ownerName, String phoneNumber, String pin) {
    if (!isValidPhoneNumber(phoneNumber)) { throw new IllegalArgumentException(...); }
    if (!isValidPin(pin))                 { throw new IllegalArgumentException(...); }
    ...
    this.balance = 0;
}
```

- The checks happen **before** any field is set, so a half-built invalid wallet never exists.
- Throwing `IllegalArgumentException` is how a constructor says "I refuse": constructors cannot return
  `false`. The test program catches it with `try { ... } catch (IllegalArgumentException e)`.
- `phoneNumber.matches("0\\d{9}")` is a regular expression: `0` then exactly nine digits (`\d{9}`), so
  10 digits starting with 0. `pin.matches("\\d{4}")` means exactly four digits. In Java source the
  backslash is written twice (`\\d`) because `\` is the escape character inside strings.
- `phoneNumber != null &&` comes first so that a `null` number is rejected instead of crashing with a
  `NullPointerException`. `&&` stops as soon as the left side is false (short-circuit evaluation).

### `deposit(double amount)`

Rejects `amount <= 0`. The helper `isPositiveAmount` is written as `amount > 0 && Double.isFinite(amount)`,
which also rejects `NaN` ("not a number") and infinity. Why that matters: `NaN <= 0` is **false**, so a
plain `if (amount <= 0) return false;` would let `NaN` through and turn the balance into `NaN` for ever.

### `withdraw(double amount, String pin)`

Four checks, in the order the brief lists them; the first one that fails returns `false` and **nothing
changes**:

1. `!this.pin.equals(pin)` — wrong PIN. `this.pin` is the field; `pin` is the parameter. Calling
   `equals` on the field (never null) means a `null` parameter simply gives `false`.
2. amount is 0 or less (or not a real number).
3. `amount > balance` — not enough money.
4. `withdrawnToday + amount > DAILY_LIMIT` — would break the daily limit. Taking out *exactly* the
   limit is allowed ("above" means `>`).

Only when all four pass do `balance`, `withdrawnToday` and `transactionCount` change.

### `transfer(MoMoWallet to, double amount, String pin)`

```java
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
```

- **Re-uses** `withdraw()` and the receiver's `deposit()` as the brief demands. All the withdraw rules
  (PIN, balance, daily limit) therefore apply to transfers automatically — this is why "transfers count
  towards the daily limit" needs no extra code.
- `to == this` compares *references*: is the receiver the very same object? The extra phone-number check
  also rejects a second object that represents the same wallet number (see
  [design decisions](06-design-decisions.md)).
- Transaction counting (confirmed with you): the sender gets +1 (from `withdraw`), the receiver gets +1
  (from `deposit`). `transfer` adds no count of its own.
- `deposit` cannot fail here: `withdraw` already proved the amount is a real number above 0.

### `changePin(String oldPin, String newPin)`

Works only if `oldPin` matches and `newPin` passes the same 4-digit rule as the constructor. Changing the
PIN is not a money transaction, so it does not touch `transactionCount`.

### Getters only

`getOwnerName()`, `getPhoneNumber()`, `getBalance()`, `getTransactionCount()`, `getMaskedPhone()`.

`getMaskedPhone()` builds `024****567` from `0241234567`:
`phoneNumber.substring(0, 3)` (characters 0–2 = `024`) + `"****"` + `phoneNumber.substring(7)`
(characters 7–9 = `567`). Because the constructor guarantees exactly 10 digits, these indexes are always safe.

### `toString()`

```java
return String.format("%s (%s): GHS %.2f", ownerName, getMaskedPhone(), balance);
```

`%s` inserts text, `%.2f` inserts a number with exactly 2 decimal places → `Ama Mensah (024****567): GHS 1200.00`.
`@Override` tells the compiler we mean to replace `Object.toString()`; if we misspelt it, the compiler
would complain instead of silently creating a new method.

### Money and rounding

`double` cannot store most decimal fractions exactly (`0.3 - 0.1` is `0.19999999999999998`). Without care,
a wallet holding GHS 0.30 could refuse to let you withdraw 0.10 and then 0.20. The private helper
`roundToPesewas` rounds every stored amount to 2 decimal places (whole pesewas), so such false refusals
cannot happen. Real banking systems go further and use `BigDecimal` or whole pesewas in a `long`; the brief
uses `double`, so the class keeps `double` and rounds.

## Why there is no `setBalance()` and no `getPin()` (README question)

- **No `setBalance()`**: the balance must only change because of a real, checked event — a deposit, a
  withdrawal or a transfer. A `setBalance(1000000)` method would let any code create money from nothing,
  skip the PIN check, skip the daily limit and leave no transaction record. The whole point of the private
  field would be lost.
- **No `getPin()`**: the PIN is a secret used to *prove* who you are. The wallet only ever needs to
  *compare* a PIN (`this.pin.equals(pin)`), never hand it out. A `getPin()` would let any code (a logging
  statement, a bug, a malicious class) read the secret and then withdraw or transfer money.

## What could go wrong if `balance` were public

Any code anywhere could write `wallet.balance = 1000000;` or `wallet.balance = -500;`:

- money appears or disappears with no deposit or withdrawal and no PIN;
- the balance can go negative, breaking the "cannot withdraw more than the balance" rule;
- the daily limit and `transactionCount` are bypassed, so records no longer match the money;
- a bug in unrelated code could corrupt a balance and nobody could find where it happened, because there is
  no single method that all changes pass through;
- the class could never later change how it stores money (e.g. switch to pesewas in a `long`) without
  breaking every program that used the field.

You can see the compiler stop exactly this: [tests/compile-errors/q1/DirectFieldAccess.java](../tests/compile-errors/q1/DirectFieldAccess.java)
fails with `balance has private access in MoMoWallet`.

## What the tests prove

[tests/q1/MoMoWalletChecks.java](../tests/q1/MoMoWalletChecks.java) checks every rule above, including
boundaries (exactly 5000.00 allowed, 5000.01 refused), failed operations leaving everything unchanged,
transaction counts, and — using reflection — that every field is private, `phoneNumber` is final, and no
`setBalance`/`getPin` method exists.

## Likely lab questions

- *Why is `isValidPin` private?* It is a detail of how the class checks its rules; outside code has no
  reason to call it, and keeping it private means we can change it freely.
- *Why `static` helpers?* They do not use any wallet's fields, only their parameter, so they do not need
  an object.
- *Can one wallet read another wallet's private fields?* Yes — `private` is per **class**, not per object.
  `transfer` still uses `to.getPhoneNumber()` for clarity.
- *Why return `boolean` instead of throwing for a failed withdrawal?* The brief asks for `boolean`; a failed
  withdrawal is a normal, expected outcome (wrong PIN, low balance), not a programming error.
