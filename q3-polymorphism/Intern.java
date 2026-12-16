/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 3: Polymorphism (Staff Payroll)
 */

/** An intern receives a fixed stipend. Only getRole() is overridden; pay comes from Employee. */
public class Intern extends Employee {

    public static final double STIPEND = 1200.0;

    public Intern(String name, String staffId) {
        super(name, staffId, STIPEND);
    }

    @Override
    public String getRole() {
        return "Intern";
    }
}
