/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 2: Inheritance (Transport Fares)
 */

/** An intercity bus run by a company. It keeps the normal Vehicle fare (no calculateFare override). */
public class IntercityBus extends Vehicle {

    private final String company;

    public IntercityBus(String registrationNumber, int capacity, double baseFare, String company) {
        super(registrationNumber, capacity, baseFare);
        this.company = company;
    }

    public String getCompany() {
        return company;
    }

    /** Adds the company to the parent's details. */
    @Override
    public String getDetails() {
        return super.getDetails() + " | Company: " + company;
    }
}
