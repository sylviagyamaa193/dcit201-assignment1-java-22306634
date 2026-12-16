/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 3: Polymorphism (Staff Payroll)
 */

/** Paid by the hour: the first 160 hours at the normal rate, any extra hours at 1.5 times the rate. */
public class HourlyEmployee extends Employee {

    private static final double REGULAR_HOURS = 160;
    private static final double OVERTIME_MULTIPLIER = 1.5;

    private double hourlyRate;
    private double hoursWorked;

    public HourlyEmployee(String name, String staffId, double hourlyRate, double hoursWorked) {
        super(name, staffId, 0); // no monthly salary: pay comes from hours worked
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    @Override
    public double calculatePay() {
        if (hoursWorked <= REGULAR_HOURS) {
            return hoursWorked * hourlyRate;
        }
        double overtimeHours = hoursWorked - REGULAR_HOURS;
        return REGULAR_HOURS * hourlyRate + overtimeHours * hourlyRate * OVERTIME_MULTIPLIER;
    }

    @Override
    public String getRole() {
        return "Hourly";
    }
}
