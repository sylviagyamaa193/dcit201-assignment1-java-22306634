/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 3: Polymorphism - automated tests for Employee, its subclasses and Payroll
 */

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.regex.Pattern;

/**
 * Automated pass/fail tests for every payroll requirement. Run by run-tests.sh.
 * The first argument is the path to the q3-polymorphism folder (used for source checks).
 */
public class PayrollChecks {

    public static void main(String[] args) {
        String sourceFolder = args.length > 0 ? args[0] : "q3-polymorphism";
        employee();
        hourly();
        commission();
        intern();
        payrollTotals();
        bonuses();
        describe();
        runTimePolymorphism();
        sourceRules(sourceFolder);
        Check.finish();
    }

    private static Employee[] sampleStaff() {
        return new Employee[] {
            new Employee("Akosua Asante", "S001", 4500.00),
            new HourlyEmployee("Yaw Darko", "H002", 25.00, 170),
            new CommissionEmployee("Efua Ansah", "C003", 2000.00, 30000.00, 0.05),
            new Intern("Kwame Boateng", "I004")
        };
    }

    private static void employee() {
        Check.section("Employee");
        for (String name : new String[] {"name", "staffId", "monthlySalary"}) {
            Field f = field(Employee.class, name);
            Check.isTrue("field " + name + " is private", f != null && Modifier.isPrivate(f.getModifiers()));
        }
        Employee e = new Employee("Akosua Asante", "S001", 4500.00);
        Check.equal("getName()", "Akosua Asante", e.getName());
        Check.equal("getStaffId()", "S001", e.getStaffId());
        Check.near("calculatePay() returns the monthly salary", 4500.0, e.calculatePay());
        Check.equal("getRole() is Salaried", "Salaried", e.getRole());
        Check.equal("toString() shows ID, name, role and pay",
                "[S001] Akosua Asante | Salaried | Pay: GHS 4500.00", e.toString());

        Employee custom = new Employee("Test", "T1", 100) {
            @Override
            public String getRole() {
                return "Custom";
            }

            @Override
            public double calculatePay() {
                return 42;
            }
        };
        Check.equal("toString() calls getRole() and calculatePay() (not the fields)",
                "[T1] Test | Custom | Pay: GHS 42.00", custom.toString());
    }

    private static void hourly() {
        Check.section("HourlyEmployee");
        Check.isTrue("extends Employee", HourlyEmployee.class.getSuperclass() == Employee.class);
        Check.near("0 hours = 0", 0.0, new HourlyEmployee("A", "H", 25, 0).calculatePay());
        Check.near("100.5 hours at 25 = 2512.50", 2512.5, new HourlyEmployee("A", "H", 25, 100.5).calculatePay());
        Check.near("exactly 160 hours at 25 = 4000 (no overtime)", 4000.0,
                new HourlyEmployee("A", "H", 25, 160).calculatePay());
        Check.near("170 hours at 25 = 160*25 + 10*25*1.5 = 4375", 4375.0,
                new HourlyEmployee("A", "H", 25, 170).calculatePay());
        Check.near("200 hours at 30 = 4800 + 40*45 = 6600", 6600.0,
                new HourlyEmployee("A", "H", 30, 200).calculatePay());
        HourlyEmployee h = new HourlyEmployee("Yaw Darko", "H002", 25, 170);
        Check.equal("getRole() is Hourly", "Hourly", h.getRole());
        Check.near("getHourlyRate()", 25.0, h.getHourlyRate());
        Check.near("getHoursWorked()", 170.0, h.getHoursWorked());
        Check.equal("toString() shows Hourly and its own pay",
                "[H002] Yaw Darko | Hourly | Pay: GHS 4375.00", h.toString());
    }

    private static void commission() {
        Check.section("CommissionEmployee");
        Check.isTrue("extends Employee", CommissionEmployee.class.getSuperclass() == Employee.class);
        CommissionEmployee c = new CommissionEmployee("Efua Ansah", "C003", 2000, 30000, 0.05);
        Check.near("pay = base 2000 + 30000 * 0.05 = 3500", 3500.0, c.calculatePay());
        Check.near("no sales: pay = base salary", 2000.0,
                new CommissionEmployee("B", "C", 2000, 0, 0.05).calculatePay());
        Check.equal("getRole() is Commission", "Commission", c.getRole());
        Check.near("getSalesTotal()", 30000.0, c.getSalesTotal());
        Check.near("getCommissionRate()", 0.05, c.getCommissionRate());
        Check.equal("toString() shows Commission and its own pay",
                "[C003] Efua Ansah | Commission | Pay: GHS 3500.00", c.toString());
    }

    private static void intern() {
        Check.section("Intern");
        Check.isTrue("extends Employee", Intern.class.getSuperclass() == Employee.class);
        Intern i = new Intern("Kwame Boateng", "I004");
        Check.near("pay is the fixed stipend of GHS 1200", 1200.0, i.calculatePay());
        Check.equal("getRole() is Intern", "Intern", i.getRole());
        Check.equal("toString() shows Intern and 1200.00", "[I004] Kwame Boateng | Intern | Pay: GHS 1200.00",
                i.toString());
        Check.isTrue("Intern overrides getRole()", declares(Intern.class, "getRole"));
        Check.isFalse("Intern does NOT override calculatePay()", declares(Intern.class, "calculatePay"));
        Check.isFalse("Intern does NOT override toString()", declares(Intern.class, "toString"));
    }

    private static void payrollTotals() {
        Check.section("Payroll.totalPayroll()");
        Check.near("total = 4500 + 4375 + 3500 + 1200 = 13575", 13575.0, Payroll.totalPayroll(sampleStaff()));
        Check.near("empty array = 0", 0.0, Payroll.totalPayroll(new Employee[0]));
        Check.near("single intern = 1200", 1200.0, Payroll.totalPayroll(new Employee[] {new Intern("I", "1")}));
    }

    private static void bonuses() {
        Check.section("Payroll.calculateBonus() overloads");
        Employee yaw = new HourlyEmployee("Yaw Darko", "H002", 25, 170);
        Check.near("calculateBonus(e) = 10% of 4375 = 437.50", 437.5, Payroll.calculateBonus(yaw));
        Check.near("calculateBonus(e, 15) = 15% of 4375 = 656.25", 656.25, Payroll.calculateBonus(yaw, 15));
        Check.near("calculateBonus(e, 10) equals calculateBonus(e)",
                Payroll.calculateBonus(yaw), Payroll.calculateBonus(yaw, 10));
        Check.near("calculateBonus(e, 0) = 0", 0.0, Payroll.calculateBonus(yaw, 0));
        Check.near("salaried 4500 at 10% = 450", 450.0, Payroll.calculateBonus(new Employee("A", "S", 4500)));

        Check.isTrue("calculateBonus(Employee) exists and is static",
                isStatic(Payroll.class, "calculateBonus", Employee.class));
        Check.isTrue("calculateBonus(Employee, double) exists and is static",
                isStatic(Payroll.class, "calculateBonus", Employee.class, double.class));
        Check.isTrue("totalPayroll(Employee[]) is static", isStatic(Payroll.class, "totalPayroll", Employee[].class));
        Check.isTrue("describe(Employee) is static", isStatic(Payroll.class, "describe", Employee.class));
    }

    private static void describe() {
        Check.section("Payroll.describe()");
        Employee[] staff = sampleStaff();
        Check.equal("salaried: fixed amount", "Akosua Asante is on a fixed amount of GHS 4500.00 per month.",
                Payroll.describe(staff[0]));
        Check.equal("hourly: hours worked", "Yaw Darko worked 170.0 hours this month.", Payroll.describe(staff[1]));
        Check.equal("commission: amount sold", "Efua Ansah sold GHS 30000.00 worth of goods this month.",
                Payroll.describe(staff[2]));
        Check.equal("intern: fixed amount", "Kwame Boateng is on a fixed amount of GHS 1200.00 per month.",
                Payroll.describe(staff[3]));
    }

    private static void runTimePolymorphism() {
        Check.section("Employee[] array uses each object's own methods");
        Employee[] staff = sampleStaff();
        String[] roles = {"Salaried", "Hourly", "Commission", "Intern"};
        double[] pays = {4500.0, 4375.0, 3500.0, 1200.0};
        for (int i = 0; i < staff.length; i++) {
            Check.equal(staff[i].getName() + " role via Employee reference", roles[i], staff[i].getRole());
            Check.near(staff[i].getName() + " pay via Employee reference", pays[i], staff[i].calculatePay());
        }
    }

    private static void sourceRules(String folder) {
        Check.section("Source rules");
        String payroll = Check.readSource(folder, "Payroll.java");
        Check.isTrue("describe() uses pattern matching: instanceof HourlyEmployee <name>",
                Pattern.compile("instanceof\\s+HourlyEmployee\\s+\\w+").matcher(payroll).find());
        Check.isTrue("describe() uses pattern matching: instanceof CommissionEmployee <name>",
                Pattern.compile("instanceof\\s+CommissionEmployee\\s+\\w+").matcher(payroll).find());

        Class<?>[] subclasses = {HourlyEmployee.class, CommissionEmployee.class, Intern.class};
        for (Class<?> type : subclasses) {
            String name = type.getSimpleName();
            String source = Check.readSource(folder, name + ".java");
            for (Method m : type.getDeclaredMethods()) {
                if (overridesParentMethod(type, m)) {
                    String header = "public " + m.getReturnType().getSimpleName() + " " + m.getName() + "(";
                    Check.isTrue(name + "." + m.getName() + "() has @Override",
                            Check.hasOverrideAnnotation(source, header));
                }
            }
        }
        String intern = Check.readSource(folder, "Intern.java");
        Check.contains("Intern passes the stipend to super", intern, "super(name, staffId, STIPEND)");
    }

    // ----- helpers -----

    private static Field field(Class<?> type, String name) {
        try {
            return type.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            return null;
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

    private static boolean isStatic(Class<?> type, String name, Class<?>... params) {
        try {
            return Modifier.isStatic(type.getMethod(name, params).getModifiers());
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static boolean overridesParentMethod(Class<?> type, Method m) {
        try {
            type.getSuperclass().getMethod(m.getName(), m.getParameterTypes());
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
