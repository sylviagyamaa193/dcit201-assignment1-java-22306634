/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 2: Inheritance - automated tests for Vehicle and its subclasses
 */

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Automated pass/fail tests for every Vehicle requirement. Run by run-tests.sh.
 * The first argument is the path to the q2-inheritance folder (used for source checks).
 */
public class VehicleChecks {

    public static void main(String[] args) {
        String sourceFolder = args.length > 0 ? args[0] : "q2-inheritance";
        vehicleStructure();
        vehicleBehaviour();
        trotro();
        taxi();
        intercityBus();
        vipBus();
        polymorphicArray();
        sourceRules(sourceFolder);
        Check.finish();
    }

    private static void vehicleStructure() {
        Check.section("Vehicle structure");
        Field reg = field(Vehicle.class, "registrationNumber");
        Field capacity = field(Vehicle.class, "capacity");
        Field baseFare = field(Vehicle.class, "baseFare");
        Field rate = field(Vehicle.class, "RATE_PER_KM");

        Check.isTrue("registrationNumber is private final", isPrivateFinal(reg));
        Check.isTrue("capacity is private final", isPrivateFinal(capacity));
        Check.isTrue("baseFare is protected", baseFare != null && Modifier.isProtected(baseFare.getModifiers()));
        Check.isTrue("RATE_PER_KM is a static final constant", rate != null
                && Modifier.isStatic(rate.getModifiers()) && Modifier.isFinal(rate.getModifiers()));
        Check.near("RATE_PER_KM is 1.50", 1.50, Vehicle.RATE_PER_KM);

        Method getReg = method(Vehicle.class, "getRegistrationNumber");
        Check.isTrue("getRegistrationNumber() is public final", getReg != null
                && Modifier.isPublic(getReg.getModifiers()) && Modifier.isFinal(getReg.getModifiers()));
        Method getCapacity = method(Vehicle.class, "getCapacity");
        Check.isTrue("getCapacity() exists and is public",
                getCapacity != null && Modifier.isPublic(getCapacity.getModifiers()));
    }

    private static void vehicleBehaviour() {
        Check.section("Vehicle behaviour");
        Vehicle v = new Vehicle("GR-1234-24", 15, 5.00);
        Check.equal("getRegistrationNumber()", "GR-1234-24", v.getRegistrationNumber());
        Check.equal("getCapacity()", 15, v.getCapacity());
        Check.near("calculateFare(20) = 5 + 1.50 * 20 = 35", 35.0, v.calculateFare(20));
        Check.near("calculateFare(0) = baseFare", 5.0, v.calculateFare(0));
        Check.equal("getDetails() matches the brief's example", "Reg: GR-1234-24 | Capacity: 15", v.getDetails());
    }

    private static void trotro() {
        Check.section("Trotro");
        Trotro t = new Trotro("GR-1234-24", 15, 5.00, "Madina - 37 Station");
        Check.isTrue("Trotro extends Vehicle", Trotro.class.getSuperclass() == Vehicle.class);
        Check.near("fare for 20 km = 5 + 0.80 * 20 = 21", 21.0, t.calculateFare(20));
        Check.near("fare for 0 km = baseFare", 5.0, t.calculateFare(0));
        Check.equal("getDetails() adds the route to super.getDetails()",
                "Reg: GR-1234-24 | Capacity: 15 | Route: Madina - 37 Station", t.getDetails());
        Check.equal("getRoute()", "Madina - 37 Station", t.getRoute());
        Check.equal("inherited getCapacity()", 15, t.getCapacity());
    }

    private static void taxi() {
        Check.section("Taxi");
        Taxi ac = new Taxi("GT-5678-23", 10.00, true);
        Taxi plain = new Taxi("GE-9999-24", 10.00, false);
        Check.isTrue("Taxi extends Vehicle", Taxi.class.getSuperclass() == Vehicle.class);
        Check.isTrue("constructor is Taxi(String, double, boolean)",
                hasConstructor(Taxi.class, String.class, double.class, boolean.class));
        Check.equal("capacity is always 4", 4, ac.getCapacity());
        Check.near("no A/C: normal Vehicle fare 10 + 1.50 * 20 = 40", 40.0, plain.calculateFare(20));
        Check.near("with A/C: 40 increased by 20% = 48", 48.0, ac.calculateFare(20));
        Check.equal("details show A/C: Yes", "Reg: GT-5678-23 | Capacity: 4 | A/C: Yes", ac.getDetails());
        Check.equal("details show A/C: No", "Reg: GE-9999-24 | Capacity: 4 | A/C: No", plain.getDetails());
        Check.isTrue("isAirConditioned()", ac.isAirConditioned() && !plain.isAirConditioned());
    }

    private static void intercityBus() {
        Check.section("IntercityBus");
        IntercityBus bus = new IntercityBus("AS-2468-22", 50, 20.00, "Kumasi Express");
        Check.isTrue("IntercityBus extends Vehicle", IntercityBus.class.getSuperclass() == Vehicle.class);
        Check.equal("getCompany()", "Kumasi Express", bus.getCompany());
        Check.near("fare is the normal Vehicle fare: 20 + 1.50 * 20 = 50", 50.0, bus.calculateFare(20));
        Check.equal("getDetails() adds the company",
                "Reg: AS-2468-22 | Capacity: 50 | Company: Kumasi Express", bus.getDetails());
        Check.isTrue("IntercityBus overrides getDetails()", declares(IntercityBus.class, "getDetails"));
        Check.isFalse("IntercityBus does NOT override calculateFare()",
                declares(IntercityBus.class, "calculateFare", double.class));
    }

    private static void vipBus() {
        Check.section("VipBus");
        VipBus vip = new VipBus("GW-1357-21", 40, 20.00, "Royal Coach", true);
        VipBus noWifi = new VipBus("GW-2468-21", 40, 20.00, "Royal Coach", false);
        Check.isTrue("VipBus extends IntercityBus", VipBus.class.getSuperclass() == IntercityBus.class);
        Check.near("fare = 1.5 * IntercityBus fare = 1.5 * 50 = 75", 75.0, vip.calculateFare(20));
        Check.near("fare does not depend on Wi-Fi", 75.0, noWifi.calculateFare(20));
        Check.equal("details include the company and Wi-Fi: Yes",
                "Reg: GW-1357-21 | Capacity: 40 | Company: Royal Coach | Wi-Fi: Yes", vip.getDetails());
        Check.equal("details show Wi-Fi: No",
                "Reg: GW-2468-21 | Capacity: 40 | Company: Royal Coach | Wi-Fi: No", noWifi.getDetails());
        Check.equal("inherited getCompany()", "Royal Coach", vip.getCompany());
        Check.isTrue("hasWifi()", vip.hasWifi() && !noWifi.hasWifi());
    }

    private static void polymorphicArray() {
        Check.section("Vehicle[] array calls each subclass's own methods");
        Vehicle[] fleet = {
            new Trotro("GR-1234-24", 15, 5.00, "Madina - 37 Station"),
            new Taxi("GT-5678-23", 10.00, true),
            new IntercityBus("AS-2468-22", 50, 20.00, "Kumasi Express"),
            new VipBus("GW-1357-21", 40, 20.00, "Royal Coach", true)
        };
        double[] expectedFares = {21.0, 48.0, 50.0, 75.0};
        String[] expectedEndings = {"Route: Madina - 37 Station", "A/C: Yes", "Company: Kumasi Express", "Wi-Fi: Yes"};
        for (int i = 0; i < fleet.length; i++) {
            String name = fleet[i].getClass().getSimpleName();
            Check.near(name + " fare via Vehicle reference", expectedFares[i], fleet[i].calculateFare(20));
            Check.isTrue(name + " details via Vehicle reference",
                    fleet[i].getDetails().endsWith(expectedEndings[i]));
        }
    }

    private static void sourceRules(String folder) {
        Check.section("Source rules (super(...), @Override, no direct use of Vehicle's private fields)");
        Class<?>[] subclasses = {Trotro.class, Taxi.class, IntercityBus.class, VipBus.class};
        for (Class<?> type : subclasses) {
            String name = type.getSimpleName();
            String source = Check.readSource(folder, name + ".java");

            Check.isTrue(name + " constructor calls super(...) first", constructorStartsWithSuper(source, name));

            for (Method m : type.getDeclaredMethods()) {
                if (overridesParentMethod(type, m)) {
                    String header = "public " + m.getReturnType().getSimpleName() + " " + m.getName() + "(";
                    Check.isTrue(name + "." + m.getName() + "() has @Override",
                            Check.hasOverrideAnnotation(source, header));
                }
            }

            // Reading Vehicle's private fields directly would not even compile; run-tests.sh proves
            // that with tests/compile-errors/q2/PrivateFieldAccess.java. Here we also make sure no
            // subclass hides them by declaring a field with the same name.
            for (String privateField : new String[] {"registrationNumber", "capacity"}) {
                Check.isTrue(name + " does not declare its own " + privateField, field(type, privateField) == null);
            }
        }
    }

    // ----- helpers -----

    private static boolean constructorStartsWithSuper(String source, String className) {
        int start = source.indexOf("public " + className + "(");
        if (start < 0) {
            return false;
        }
        int brace = source.indexOf('{', start);
        return brace >= 0 && source.substring(brace + 1).stripLeading().startsWith("super(");
    }

    private static boolean overridesParentMethod(Class<?> type, Method m) {
        try {
            type.getSuperclass().getMethod(m.getName(), m.getParameterTypes());
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static boolean declares(Class<?> type, String name, Class<?>... params) {
        try {
            type.getDeclaredMethod(name, params);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static boolean hasConstructor(Class<?> type, Class<?>... params) {
        try {
            type.getConstructor(params);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Field field(Class<?> type, String name) {
        try {
            return type.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    private static Method method(Class<?> type, String name) {
        try {
            return type.getDeclaredMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static boolean isPrivateFinal(Field f) {
        return f != null && Modifier.isPrivate(f.getModifiers()) && Modifier.isFinal(f.getModifiers());
    }
}
