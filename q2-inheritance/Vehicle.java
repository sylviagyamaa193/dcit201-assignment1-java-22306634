/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 2: Inheritance (Transport Fares)
 */

/**
 * The parent class for every vehicle. Code that all vehicles share
 * (registration number, capacity, base fare, the default fare rule) is written once here.
 */
public class Vehicle {

    /** Charge per kilometre used by the default fare rule. */
    public static final double RATE_PER_KM = 1.50;

    private final String registrationNumber;
    private final int capacity;
    protected double baseFare;

    public Vehicle(String registrationNumber, int capacity, double baseFare) {
        this.registrationNumber = registrationNumber;
        this.capacity = capacity;
        this.baseFare = baseFare;
    }

    /** final: no subclass is allowed to override this method. */
    public final String getRegistrationNumber() {
        return registrationNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    /** Default fare: baseFare + RATE_PER_KM * km. Subclasses may override this. */
    public double calculateFare(double km) {
        return baseFare + RATE_PER_KM * km;
    }

    /** For example: Reg: GR-1234-24 | Capacity: 15 */
    public String getDetails() {
        return "Reg: " + registrationNumber + " | Capacity: " + capacity;
    }
}
