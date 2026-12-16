/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 2: Inheritance (Transport Fares)
 */

/** A VIP bus is an IntercityBus that may have Wi-Fi and costs 1.5 times the IntercityBus fare. */
public class VipBus extends IntercityBus {

    private static final double VIP_MULTIPLIER = 1.5;

    private final boolean hasWifi;

    public VipBus(String registrationNumber, int capacity, double baseFare, String company, boolean hasWifi) {
        super(registrationNumber, capacity, baseFare, company);
        this.hasWifi = hasWifi;
    }

    public boolean hasWifi() {
        return hasWifi;
    }

    /** 1.5 times the IntercityBus fare (which IntercityBus inherits from Vehicle). */
    @Override
    public double calculateFare(double km) {
        return VIP_MULTIPLIER * super.calculateFare(km);
    }

    /** Adds whether the bus has Wi-Fi to the IntercityBus details (which include the company). */
    @Override
    public String getDetails() {
        return super.getDetails() + " | Wi-Fi: " + (hasWifi ? "Yes" : "No");
    }
}
