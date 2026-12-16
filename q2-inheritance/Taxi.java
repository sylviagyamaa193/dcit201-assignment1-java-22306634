/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 2: Inheritance (Transport Fares)
 */

/** A taxi always carries 4 passengers and costs 20% more when it is air-conditioned. */
public class Taxi extends Vehicle {

    private static final int TAXI_CAPACITY = 4;
    private static final double AC_MULTIPLIER = 1.20;

    private final boolean airConditioned;

    public Taxi(String reg, double baseFare, boolean airConditioned) {
        super(reg, TAXI_CAPACITY, baseFare);
        this.airConditioned = airConditioned;
    }

    public boolean isAirConditioned() {
        return airConditioned;
    }

    /** The normal Vehicle fare, increased by 20% if the taxi has A/C. */
    @Override
    public double calculateFare(double km) {
        double fare = super.calculateFare(km);
        if (airConditioned) {
            fare = fare * AC_MULTIPLIER;
        }
        return fare;
    }

    /** Adds whether the taxi has A/C to the parent's details. */
    @Override
    public String getDetails() {
        return super.getDetails() + " | A/C: " + (airConditioned ? "Yes" : "No");
    }
}
