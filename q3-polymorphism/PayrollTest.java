/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 3: Polymorphism (Staff Payroll) - test program
 */

/**
 * Puts one of each type of employee in an Employee[] array, prints each one,
 * the total payroll, both versions of the bonus, and describe() for every employee.
 */
public class PayrollTest {

    public static void main(String[] args) {
        System.out.println("=== Question 3: Staff Payroll (Polymorphism) ===");

        Employee[] staff = {
            new Employee("Akosua Asante", "S001", 4500.00),
            new HourlyEmployee("Yaw Darko", "H002", 25.00, 170),
            new CommissionEmployee("Efua Ansah", "C003", 2000.00, 30000.00, 0.05),
            new Intern("Kwame Boateng", "I004")
        };

        System.out.println();
        System.out.println("--- Staff (toString uses each object's own getRole() and calculatePay()) ---");
        for (Employee e : staff) {
            System.out.println(e);
        }

        System.out.println();
        System.out.printf("Total payroll: GHS %.2f%n", Payroll.totalPayroll(staff));

        Employee chosen = staff[1];
        System.out.println();
        System.out.println("--- Bonus for " + chosen.getName() + " (overloaded calculateBonus) ---");
        System.out.printf("calculateBonus(e)      [default 10%%]: GHS %.2f%n", Payroll.calculateBonus(chosen));
        System.out.printf("calculateBonus(e, 15)  [15%%]:         GHS %.2f%n", Payroll.calculateBonus(chosen, 15));

        System.out.println();
        System.out.println("--- describe() for every employee (pattern matching with instanceof) ---");
        for (Employee e : staff) {
            System.out.println(Payroll.describe(e));
        }
    }
}
