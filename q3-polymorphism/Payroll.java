/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 3: Polymorphism (Staff Payroll)
 */

/** Payroll helpers. Every method works on Employee, and each object works out its own pay. */
public class Payroll {

    private static final double DEFAULT_BONUS_PERCENT = 10;

    /** Adds up calculatePay() for every employee; each object uses its own version (run-time polymorphism). */
    public static double totalPayroll(Employee[] staff) {
        double total = 0;
        for (Employee e : staff) {
            total += e.calculatePay();
        }
        return total;
    }

    /** A bonus of 10% of the employee's pay. Overloaded with the version below (compile-time polymorphism). */
    public static double calculateBonus(Employee e) {
        return calculateBonus(e, DEFAULT_BONUS_PERCENT);
    }

    /** A bonus of the given percent of the employee's pay, e.g. percent = 15 means 15%. */
    public static double calculateBonus(Employee e, double percent) {
        return e.calculatePay() * percent / 100;
    }

    /** Uses pattern matching with instanceof to describe how the employee is paid. */
    public static String describe(Employee e) {
        if (e instanceof HourlyEmployee hourly) {
            return String.format("%s worked %.1f hours this month.", hourly.getName(), hourly.getHoursWorked());
        } else if (e instanceof CommissionEmployee commission) {
            return String.format("%s sold GHS %.2f worth of goods this month.",
                    commission.getName(), commission.getSalesTotal());
        } else {
            return String.format("%s is on a fixed amount of GHS %.2f per month.", e.getName(), e.calculatePay());
        }
    }
}
