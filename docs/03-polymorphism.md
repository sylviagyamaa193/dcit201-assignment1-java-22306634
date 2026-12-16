# Polymorphism — Question 3 (Staff Payroll)

Files: [Employee.java](../q3-polymorphism/Employee.java), [HourlyEmployee.java](../q3-polymorphism/HourlyEmployee.java),
[CommissionEmployee.java](../q3-polymorphism/CommissionEmployee.java), [Intern.java](../q3-polymorphism/Intern.java),
[Payroll.java](../q3-polymorphism/Payroll.java), [PayrollTest.java](../q3-polymorphism/PayrollTest.java)

## The idea in one paragraph

Polymorphism ("many forms") means **one piece of code works with many types of object, and each object
behaves in its own way**. The payroll loop only knows it has an `Employee[]`; it calls `calculatePay()` and
`getRole()` and each object answers for itself. Java has two kinds:

- **Compile-time polymorphism (overloading)** — several methods with the same name but different
  parameters. The **compiler** picks one by looking at the arguments.
- **Run-time polymorphism (overriding + dynamic dispatch)** — a subclass replaces a parent method. The
  **JVM** picks the version at run time by looking at the actual object.

## The classes

| Class | Pay rule (`calculatePay()`) | Role (`getRole()`) |
|---|---|---|
| `Employee` | `monthlySalary` | `"Salaried"` |
| `HourlyEmployee` | first 160 h × rate, extra hours × rate × 1.5 | `"Hourly"` |
| `CommissionEmployee` | `super.calculatePay()` (base salary) + sales × rate | `"Commission"` |
| `Intern` | inherited from `Employee` (stipend passed to `super`) | `"Intern"` |

Points worth explaining in the lab:

- `HourlyEmployee` calls `super(name, staffId, 0)`: it has no monthly salary, so 0 is stored. Its pay comes
  entirely from its own `calculatePay()`.
- `CommissionEmployee` passes the **base salary** up as `monthlySalary`, so `super.calculatePay()` returns
  the base salary. Its commission rate is a fraction (`0.05` = 5%) because the brief's formula is literally
  "sales times rate".
- `Intern` overrides **only** `getRole()`. It passes `STIPEND` (1200.0) to `super`, so `Employee`'s
  `calculatePay()` already returns the right amount. No pay code is repeated.
- Overtime: at exactly 160 hours there is no overtime (`hoursWorked <= 160`). 170 h at GHS 25 =
  160 × 25 + 10 × 25 × 1.5 = 4000 + 375 = **GHS 4375.00**.

## `toString()` calls methods, not fields

```java
@Override
public String toString() {
    return String.format("[%s] %s | %s | Pay: GHS %.2f", staffId, name, getRole(), calculatePay());
}
```

`toString()` is written **once**, in `Employee`, yet an `Intern` prints `Intern` and an `HourlyEmployee`
prints its overtime pay. Inside `toString()`, `getRole()` really means `this.getRole()`, and `this` is the
actual object — so the subclass's override runs. If `toString()` had used the `monthlySalary` field
directly, an hourly worker would print `GHS 0.00`.

## Compile-time polymorphism in this code (README question)

**`Payroll.calculateBonus` is overloaded:**

```java
private static final double DEFAULT_BONUS_PERCENT = 10;

public static double calculateBonus(Employee e) {
    return calculateBonus(e, DEFAULT_BONUS_PERCENT);
}

public static double calculateBonus(Employee e, double percent) {
    return e.calculatePay() * percent / 100;
}
```

Same name, different parameter lists. When `PayrollTest` writes `Payroll.calculateBonus(chosen)` the
compiler binds it to the one-parameter version; `Payroll.calculateBonus(chosen, 15)` binds to the
two-parameter version. The decision is made when the code is compiled, from the number and types of the
arguments — the objects do not even exist yet. The one-parameter version re-uses the other with 10, so the
bonus formula exists in one place. (`percent` = 15 means 15%, as you confirmed.)

## Run-time polymorphism in this code (README question)

- `calculatePay()` is overridden in `HourlyEmployee` and `CommissionEmployee`, and `getRole()` in all three
  subclasses.
- `Payroll.totalPayroll(Employee[] staff)` calls `e.calculatePay()` on each element. The variable `e` has
  type `Employee`, but the JVM looks at the **actual object** each time and runs that class's version.
- `System.out.println(e)` calls `toString()`, which calls `getRole()` and `calculatePay()` — again chosen per
  object at run time.
- `CommissionEmployee.calculatePay()` calls `super.calculatePay()`, explicitly asking for the parent's
  version as part of its own.

## Why each employee prints the correct role from an `Employee[]` (README question)

The array's type (`Employee[]`) only decides **what you are allowed to call** — any method `Employee`
declares, such as `getRole()`. It does not decide **which version runs**. Every Java object remembers the
class it was created from (`new Intern(...)` makes an `Intern`, even when stored in an `Employee` slot).
When `getRole()` is called, the JVM uses **dynamic method dispatch**: it starts at the object's real class
and uses the first `getRole()` it finds going up the hierarchy. For an `Intern` that is `Intern.getRole()`
→ `"Intern"`; for a plain `Employee` it is `Employee.getRole()` → `"Salaried"`. That is why one loop
prints four different roles.

## Pattern matching with `instanceof` in `describe()`

```java
if (e instanceof HourlyEmployee hourly) {
    return String.format("%s worked %.1f hours this month.", hourly.getName(), hourly.getHoursWorked());
} else if (e instanceof CommissionEmployee commission) {
    return String.format("%s sold GHS %.2f worth of goods this month.", ...commission.getSalesTotal());
} else {
    return String.format("%s is on a fixed amount of GHS %.2f per month.", e.getName(), e.calculatePay());
}
```

- `e instanceof HourlyEmployee hourly` does two things at once: tests the type **and**, if it matches,
  creates a variable `hourly` of type `HourlyEmployee`. Before Java 16 you had to write the test and then a
  cast: `HourlyEmployee hourly = (HourlyEmployee) e;`.
- The new variable is needed because `getHoursWorked()` and `getSalesTotal()` exist only in the subclasses;
  through an `Employee` reference the compiler will not let you call them.
- Salaried staff and interns both reach the `else`: they are on a fixed amount.
- This feature needs **Java 16 or newer**. The tests compile with `--release 17`, so the code also works on
  Java 17 lab machines.

## Worked results (from `PayrollTest`)

| Employee | Pay |
|---|---|
| Akosua Asante, salaried 4500 | GHS 4500.00 |
| Yaw Darko, 170 h at 25 | GHS 4375.00 |
| Efua Ansah, base 2000 + 30000 × 0.05 | GHS 3500.00 |
| Kwame Boateng, intern | GHS 1200.00 |
| **Total payroll** | **GHS 13575.00** |

Bonus for Yaw Darko: 10% = GHS 437.50, 15% = GHS 656.25.

## What the tests prove

[tests/q3/PayrollChecks.java](../tests/q3/PayrollChecks.java) checks every pay rule (0 h, exactly 160 h, 170 h,
200 h), every role, the exact `toString()` output, that `toString()` uses the methods (an anonymous subclass
with a custom role and pay prints *its* values), the total, both bonus overloads (and that both are
`static`), every `describe()` sentence, that `Intern` overrides only `getRole()`, that `describe()` really
uses `instanceof` pattern matching, and that every override has `@Override`.

## Likely lab questions

- *Is overriding `toString()` compile-time or run-time polymorphism?* Run-time: `println(e)` calls
  `toString()` through an `Object`/`Employee` reference and the object's own version runs.
- *Could `describe()` be done without `instanceof`?* Yes — by adding an overridden method such as
  `getPayDetails()` to each class. That is usually better design; the brief asks for `instanceof` so you
  practise pattern matching.
- *Why are the `Payroll` methods `static`?* They do not need any `Payroll` object or state; they only work on
  the employees passed in.
