/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 3: Polymorphism (Staff Payroll)
 */

/** A salaried member of staff. The other staff types extend this class and change how pay works. */
public class Employee {

    private String name;
    private String staffId;
    private double monthlySalary;

    public Employee(String name, String staffId, double monthlySalary) {
        this.name = name;
        this.staffId = staffId;
        this.monthlySalary = monthlySalary;
    }

    public String getName() {
        return name;
    }

    public String getStaffId() {
        return staffId;
    }

    /** A salaried employee is paid their monthly salary. Subclasses override this. */
    public double calculatePay() {
        return monthlySalary;
    }

    public String getRole() {
        return "Salaried";
    }

    /**
     * Calls getRole() and calculatePay() instead of reading the fields, so at run time
     * each subclass's own overridden versions are used.
     */
    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Pay: GHS %.2f", staffId, name, getRole(), calculatePay());
    }
}
