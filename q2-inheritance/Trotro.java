/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 2: Inheritance (Transport Fares)
 */

/** A trotro (minibus) that runs on a fixed route and charges less per kilometre. */
public class Trotro extends Vehicle {

    private static final double TROTRO_RATE_PER_KM = 0.80;

    private final String route;

    public Trotro(String registrationNumber, int capacity, double baseFare, String route) {
        super(registrationNumber, capacity, baseFare);
        this.route = route;
    }

    public String getRoute() {
        return route;
    }

    /** Trotro fare: baseFare + 0.80 * km (baseFare is protected, so it is visible here). */
    @Override
    public double calculateFare(double km) {
        return baseFare + TROTRO_RATE_PER_KM * km;
    }

    /** Adds the route to the parent's details. */
    @Override
    public String getDetails() {
        return super.getDetails() + " | Route: " + route;
    }
}
