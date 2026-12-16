# Inheritance — Question 2 (Transport Fares)

Files: [Vehicle.java](../q2-inheritance/Vehicle.java), [Trotro.java](../q2-inheritance/Trotro.java),
[Taxi.java](../q2-inheritance/Taxi.java), [IntercityBus.java](../q2-inheritance/IntercityBus.java),
[VipBus.java](../q2-inheritance/VipBus.java), [VehicleTest.java](../q2-inheritance/VehicleTest.java)

## The idea in one paragraph

Inheritance lets one class (**subclass**, child) be built on top of another (**superclass**, parent) with
`extends`. The child automatically gets the parent's public and protected methods and fields, so code that
every vehicle shares is written **once** in `Vehicle`. Each child then adds what is new (a route, a company,
Wi-Fi) and **overrides** only the methods that work differently (fare rules, details). An "is-a" test tells
you when inheritance fits: a Trotro *is a* Vehicle; a VipBus *is an* IntercityBus.

## The class hierarchy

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

## Access levels used, and why

| Member | Modifier | Why |
|---|---|---|
| `registrationNumber`, `capacity` | `private final` | Only `Vehicle` may touch them; set once in the constructor. Subclasses read them through `getRegistrationNumber()` / `getCapacity()` or `super.getDetails()`. |
| `baseFare` | `protected` | Visible to subclasses (and the same package) so `Trotro.calculateFare` can use it directly, as the brief's formula `baseFare + 0.80 * km` expects. |
| `RATE_PER_KM` | `public static final` | A shared constant (1.50). The brief does not give its access level; `public` is safe for a constant that cannot change. |
| `getRegistrationNumber()` | `public final` | `final` on a method = **no subclass may override it**. A registration number is a legal identity that no vehicle type should be able to fake. |

`private` fields are **not** inherited in the sense of being accessible: a `Trotro` object still *has* a
`registrationNumber` (it lives inside the object), but `Trotro`'s code cannot name it. The fixture
[tests/compile-errors/q2/PrivateFieldAccess.java](../tests/compile-errors/q2/PrivateFieldAccess.java) proves this
— it fails with `registrationNumber has private access in Vehicle`.

## Constructors and `super(...)`

Constructors are **not** inherited. Every subclass constructor must build the `Vehicle` part first by calling
`super(...)` as its **first statement**:

```java
public Taxi(String reg, double baseFare, boolean airConditioned) {
    super(reg, TAXI_CAPACITY, baseFare);   // capacity is always 4
    this.airConditioned = airConditioned;
}
```

- `Taxi` has no capacity parameter: the brief fixes the constructor as `Taxi(String reg, double baseFare,
  boolean airConditioned)`, and it passes the constant `TAXI_CAPACITY = 4` up to `Vehicle`. Using a
  `static` constant inside `super(...)` is allowed; using an instance field there would not be, because the
  object is not built yet.
- `VipBus` calls `super(registrationNumber, capacity, baseFare, company)`, which runs `IntercityBus`'s
  constructor, which in turn calls `Vehicle`'s. Construction always goes from the top of the hierarchy down.
- The brief does not give the parameter order for `Trotro`, `IntercityBus` and `VipBus`; they follow
  `Vehicle`'s order and add the new field at the end (see [design decisions](06-design-decisions.md)).

## Overriding and `super.method()`

| Class | `calculateFare(km)` | `getDetails()` |
|---|---|---|
| `Vehicle` | `baseFare + RATE_PER_KM * km` | `Reg: GR-1234-24 \| Capacity: 15` |
| `Trotro` | overrides: `baseFare + 0.80 * km` | `super.getDetails() + " \| Route: ..."` |
| `Taxi` | overrides: `super.calculateFare(km)`, then × 1.20 if A/C | `super.getDetails() + " \| A/C: Yes/No"` |
| `IntercityBus` | **not overridden** — inherits `Vehicle`'s | `super.getDetails() + " \| Company: ..."` |
| `VipBus` | overrides: `1.5 * super.calculateFare(km)` | `super.getDetails() + " \| Wi-Fi: Yes/No"` |

- `super.calculateFare(km)` calls the **parent's** version, so `Taxi` re-uses the normal fare instead of
  copying the formula. If the company changes `RATE_PER_KM`, taxis follow automatically.
- In `VipBus`, `super` means `IntercityBus`. `IntercityBus` has no `calculateFare` of its own, so Java keeps
  looking upward and runs `Vehicle`'s. That is exactly "1.5 times the IntercityBus fare".
- In `VipBus.getDetails()`, `super.getDetails()` is `IntercityBus`'s version, which already includes the
  company. Each level adds one piece: `Reg | Capacity` → `+ Company` → `+ Wi-Fi`.
- `@Override` is on every overriding method. It asks the compiler to check that the method really overrides
  something. Without it, a typo like `calculatefare` would silently create a *new* method and the fare rule
  would never run.

## Worked fares for a 20 km trip (from `VehicleTest`)

| Vehicle | Calculation | Fare |
|---|---|---|
| Trotro, base 5.00 | 5 + 0.80 × 20 | GHS 21.00 |
| Taxi with A/C, base 10.00 | (10 + 1.50 × 20) × 1.20 = 40 × 1.20 | GHS 48.00 |
| IntercityBus, base 20.00 | 20 + 1.50 × 20 | GHS 50.00 |
| VipBus, base 20.00 | 1.5 × 50 | GHS 75.00 |
| Taxi without A/C (extra line), base 10.00 | 10 + 1.50 × 20 | GHS 40.00 |

## The `Vehicle[]` array

```java
Vehicle[] fleet = { new Trotro(...), new Taxi(...), new IntercityBus(...), new VipBus(...) };
for (Vehicle vehicle : fleet) {
    vehicle.getDetails();          // each object's own version runs
    vehicle.calculateFare(20);
}
```

A `Vehicle` variable can hold any subclass object (an `IntercityBus` *is a* `Vehicle`). When a method is
called, Java uses the **actual object's** version. This is polymorphism, which Question 3 explores further.
`getClass().getSimpleName()` prints the real class name of each object.

## Trying to override `getRegistrationNumber()` in `Taxi` (README question)

Adding this to `Taxi`:

```java
@Override
public String getRegistrationNumber() {
    return "TAXI-" + super.getRegistrationNumber();
}
```

makes the compiler refuse the whole file, because a `final` method cannot be overridden. Running
`javac *.java` in `q2-inheritance` with OpenJDK 21 prints:

```
Taxi.java:25: error: getRegistrationNumber() in Taxi cannot override getRegistrationNumber() in Vehicle
    public String getRegistrationNumber() {
                  ^
  overridden method is final
1 error
```

(The line number depends on where you put the method.) The fixture
[tests/compile-errors/q2/Taxi.java](../tests/compile-errors/q2/Taxi.java) reproduces it on every test run.

**Explanation:** `Vehicle` declares `getRegistrationNumber()` as `final`, which means "this is the last word —
no subclass may replace it". Overriding is checked at compile time, so `javac` stops before any code runs.
This protects an invariant: whatever type of vehicle you hold, `getRegistrationNumber()` always returns the
real registration number stored by `Vehicle`, so no subclass can disguise a vehicle's identity.

## What the tests prove

[tests/q2/VehicleChecks.java](../tests/q2/VehicleChecks.java) checks the field modifiers, the `final` getter,
each superclass link (`VipBus` → `IntercityBus` → `Vehicle`), every fare and details string, that
`IntercityBus` does **not** override `calculateFare`, that every subclass constructor starts with `super(`,
that every overriding method has `@Override` (by reading the source), and that no subclass declares its own
`registrationNumber`/`capacity` field.

## Likely lab questions

- *What is the difference between overriding and overloading?* Overriding = same name **and** same
  parameters in a subclass, chosen at run time. Overloading = same name, **different** parameters, chosen at
  compile time (see Question 3).
- *Why not make `baseFare` private too?* The brief asks for `protected` so subclasses can use it in their fare
  formulas. The trade-off: subclasses could also change it, which is less safe than a getter.
- *What if a subclass constructor does not call `super(...)`?* Java inserts `super()` (no arguments) for you.
  `Vehicle` has no no-argument constructor, so that would be a compile error. Every constructor here calls
  `super(...)` explicitly, as the brief requires.
- *Can `VipBus` call `getCompany()`?* Yes, it inherits it from `IntercityBus`.
