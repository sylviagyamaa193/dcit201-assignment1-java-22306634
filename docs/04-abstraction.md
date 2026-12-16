# Abstraction — Question 4 (Student Notification Service)

Files: [Notification.java](../q4-abstraction/Notification.java), [Schedulable.java](../q4-abstraction/Schedulable.java),
[SmsNotification.java](../q4-abstraction/SmsNotification.java), [EmailNotification.java](../q4-abstraction/EmailNotification.java),
[PushNotification.java](../q4-abstraction/PushNotification.java), [NotificationService.java](../q4-abstraction/NotificationService.java),
[NotificationTest.java](../q4-abstraction/NotificationTest.java)

## The idea in one paragraph

Abstraction means **depending on what something does, not on how it does it**. `NotificationService` only
knows "a notification has a channel, can check its recipient, has a cost and can be sent" and "some things
can be scheduled". It never mentions SMS, email or push. A new channel (WhatsApp, say) could be added
tomorrow without changing a single line of `NotificationService`. Java gives two tools for this:
**abstract classes** and **interfaces**.

## The abstract class `Notification`

```java
public abstract class Notification {
    private final String recipient;
    private final String message;

    protected Notification(String recipient, String message) { ... }

    public abstract String getChannel();
    public abstract boolean isValidRecipient();
    public abstract double getCost();

    public final String send() { ... }
}
```

- `abstract class` — a class that is **incomplete on purpose**. It cannot be created with `new`.
- **Abstract methods** (`getChannel`, `isValidRecipient`, `getCost`) have no body, only a promise. Every
  concrete subclass **must** implement them or it will not compile.
- **Concrete parts** — the fields, constructor, getters and `send()` — are shared code written once. This is
  what an interface cannot hold (an interface has no instance fields or constructors).
- The constructor is `protected`: only subclasses (and classes in the same package) need to call it, through
  `super(recipient, message)`. Even a `public` constructor would not allow `new Notification(...)`, because
  the class is abstract.

### `send()` is `final` — the Template Method pattern

```java
public final String send() {
    if (!isValidRecipient()) {
        return "FAILED [" + getChannel() + "] invalid recipient: " + recipient;
    }
    String preview = message;
    if (message.length() > PREVIEW_LENGTH) {            // PREVIEW_LENGTH = 30
        preview = message.substring(0, PREVIEW_LENGTH) + "...";
    }
    return String.format("SENT [%s] to %s: \"%s\" | Cost: GHS %.2f", getChannel(), recipient, preview, getCost());
}
```

`send()` fixes the **steps** (validate → build preview → report channel, recipient and cost) and calls the
abstract methods for the **channel-specific details**. When `send()` runs on an `SmsNotification`,
`getChannel()` runs the SMS version — run-time polymorphism inside an abstract class. `final` stops any
subclass from changing the steps (for example, skipping the validity check).

- A message of exactly 30 characters is shown in full; 31 or more shows the first 30 plus `...`.
- The preview only affects what is displayed. The SMS **cost** is calculated from the full message.

## The interface `Schedulable`

```java
public interface Schedulable {
    String schedule(String dateTime);
}
```

An interface is a pure **capability**: "this can be scheduled". Methods in an interface are automatically
`public` and `abstract`. A class can `extend` only one class but can `implement` many interfaces.

## The three channels

| Class | Extends / implements | Valid recipient | Cost |
|---|---|---|---|
| `SmsNotification` | `Notification`, `Schedulable` | 10 digits starting with 0 (`0\d{9}`) | GHS 0.05 per 160 characters or part of 160 |
| `EmailNotification` | `Notification`, `Schedulable` | contains `@` with a `.` somewhere after it | free |
| `PushNotification` | `Notification` only | starts with `tok_` and is at least 12 characters | free |

- SMS cost: `(int) Math.ceil(length / 160.0)` gives the number of SMS parts — 1 to 160 characters = 1,
  161 to 320 = 2, and so on — then × 0.05. Dividing by `160.0` (a `double`) matters: `length / 160` with two
  `int`s would throw away the remainder before `ceil` could round up. An empty message is 0 parts = GHS 0.00.
- Email check: `indexOf('@')` finds the `@`; `indexOf('.', at + 1)` looks for a `.` **after** it. So
  `first.last@domain` is invalid (its only dot is before the `@`). The brief's rule is followed literally,
  so unusual addresses like `@x.y` pass — see [design decisions](06-design-decisions.md).
- Push tokens are case-sensitive: `TOK_12345678` is invalid.

## `NotificationService`

```java
private final List<Notification> notifications = new ArrayList<>();
```

- The list's type is `List<Notification>` (the interface type `List` and the abstract type `Notification`),
  so it can hold any notification and the service is never tied to a concrete class.
- `add()` rejects `null` straight away with `IllegalArgumentException`, so `sendAll()` can never crash
  halfway through the list.
- `sendAll()` prints `send()` for each notification and adds up `getCost()` **only for valid recipients**
  (an invalid long SMS costs nothing because it is never sent).
- `scheduleAll(dateTime)` uses `notification instanceof Schedulable schedulable` to keep only channels that
  can be scheduled, and `isValidRecipient()` to skip invalid ones. It prints each confirmation and returns
  how many were scheduled (as you chose). Push notifications are never scheduled because
  `PushNotification` does not implement `Schedulable`.

## Trying `new Notification(...)` in `main` (README question)

Adding `Notification test = new Notification("0241234567", "Hello");` at the start of `main` in
`NotificationTest.java` and running `javac *.java` with OpenJDK 21 prints:

```
NotificationTest.java:14: error: Notification is abstract; cannot be instantiated
        Notification test = new Notification("0241234567", "Hello");
                            ^
1 error
```

The fixture [tests/compile-errors/q4/NewNotification.java](../tests/compile-errors/q4/NewNotification.java)
reproduces it on every test run, together with a second rule: `Schedulable later = new PushNotification(...)`
fails with `incompatible types: PushNotification cannot be converted to Schedulable`.

**Explanation:** `Notification` is declared `abstract`, so it is not a complete type — `getChannel()`,
`isValidRecipient()` and `getCost()` have no bodies. If Java let you create one, calling `send()` would call
methods that do not exist. The compiler therefore forbids `new` on any abstract class. You can still use
`Notification` as a **variable type** (`Notification n = new SmsNotification(...)` is fine) — that is
exactly how the service's list works.

## Why `Notification` is an abstract class but `Schedulable` is an interface (README question)

- **`Notification` is an abstract class** because every notification shares **state and code**: the
  `recipient` and `message` fields, a constructor, getters, and the complete `send()` algorithm. Only an
  abstract class can hold instance fields, constructors and `final` concrete methods like `send()`. Also,
  every subclass truly **is a** notification — a single "is-a" parent fits.
- **`Schedulable` is an interface** because it is a **capability** that only some classes have, not what
  they are. SMS and email can be scheduled; push cannot. It carries no state, only a promise
  (`schedule(String)`). Because a class may implement many interfaces but extend only one class, SMS can be
  both a `Notification` *and* `Schedulable`. Making scheduling part of `Notification` would wrongly force
  `PushNotification` to support it. An interface also lets unrelated classes (an exam timetable, a meeting)
  be `Schedulable` without being notifications.

## What the tests prove

[tests/q4/NotificationChecks.java](../tests/q4/NotificationChecks.java) checks that `Notification` is abstract
with private final fields, three abstract methods and a `public final send()`; that `Schedulable` is an
interface; that SMS and email are `Schedulable` and push is not; every validity rule (including edge cases);
SMS costs at 0, 1, 160, 161, 320 and 321 characters; the 30-character preview boundary; the failure message;
`sendAll()` totals and printed lines; `scheduleAll()` filtering and count; that the service works with a
brand-new anonymous `Notification` type it has never seen; and that `NotificationService.java` never mentions
the concrete classes. The fixture also proves `Schedulable later = new PushNotification(...)` does not compile.

## Likely lab questions

- *Can an abstract class have a constructor if you cannot instantiate it?* Yes — subclasses call it with
  `super(...)` to set the shared fields.
- *Can an abstract class have no abstract methods?* Yes, but then it is abstract only to stop direct `new`.
- *Since Java 8 interfaces can have `default` methods — why not put `send()` there?* Interfaces still cannot
  have instance fields or constructors, so `recipient` and `message` would have nowhere to live, and a
  `default` method cannot be `final`.
