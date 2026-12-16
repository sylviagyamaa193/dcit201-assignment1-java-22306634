/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 3: Polymorphism (Staff Payroll)
 */

/** Paid a base salary plus a commission on sales (commissionRate is a fraction, e.g. 0.05 = 5%). */
public class CommissionEmployee extends Employee {

    private double salesTotal;
    private double commissionRate;

    public CommissionEmployee(String name, String staffId, double baseSalary,
                              double salesTotal, double commissionRate) {
        super(name, staffId, baseSalary); // the base salary is stored as Employee's monthlySalary
        this.salesTotal = salesTotal;
        this.commissionRate = commissionRate;
    }

    public double getSalesTotal() {
        return salesTotal;
    }

    public double getCommissionRate() {
        return commissionRate;
    }

    /** Base salary (from super.calculatePay()) plus sales times the commission rate. */
    @Override
    public double calculatePay() {
        return super.calculatePay() + salesTotal * commissionRate;
    }

    @Override
    public String getRole() {
        return "Commission";
    }
}
