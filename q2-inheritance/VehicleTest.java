/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 2: Inheritance (Transport Fares) - test program
 */

/**
 * Stores one of each vehicle type in a Vehicle[] array and prints each one's
 * details and its fare for a 20 km trip.
 */
public class VehicleTest {

    private static final double TRIP_KM = 20;

    public static void main(String[] args) {
        System.out.println("=== Question 2: Transport Fares (Inheritance) ===");
        System.out.println("Rate per km (Vehicle default): GHS " + String.format("%.2f", Vehicle.RATE_PER_KM));
        System.out.println();

        Vehicle[] fleet = {
            new Trotro("GR-1234-24", 15, 5.00, "Madina - 37 Station"),
            new Taxi("GT-5678-23", 10.00, true),
            new IntercityBus("AS-2468-22", 50, 20.00, "Kumasi Express"),
            new VipBus("GW-1357-21", 40, 20.00, "Royal Coach", true)
        };

        for (Vehicle vehicle : fleet) {
            printVehicle(vehicle);
        }

        System.out.println("--- Extra: the same taxi rule without A/C (no 20% increase) ---");
        printVehicle(new Taxi("GE-9999-24", 10.00, false));
    }

    private static void printVehicle(Vehicle vehicle) {
        System.out.println(vehicle.getClass().getSimpleName());
        System.out.println("  " + vehicle.getDetails());
        System.out.printf("  Fare for %.0f km: GHS %.2f%n", TRIP_KM, vehicle.calculateFare(TRIP_KM));
        System.out.println();
    }
}
