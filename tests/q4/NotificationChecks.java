/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 4: Abstraction - automated tests for Notification, its subclasses and NotificationService
 */

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Automated pass/fail tests for every notification requirement. Run by run-tests.sh.
 * The first argument is the path to the q4-abstraction folder (used for source checks).
 */
public class NotificationChecks {

    private static final String DATE = "2026-12-20 08:00";

    public static void main(String[] args) {
        String sourceFolder = args.length > 0 ? args[0] : "q4-abstraction";
        structure();
        sms();
        email();
        push();
        send();
        service();
        sourceRules(sourceFolder);
        Check.finish();
    }

    private static void structure() {
        Check.section("Notification and Schedulable structure");
        Check.isTrue("Notification is abstract", Modifier.isAbstract(Notification.class.getModifiers()));
        for (String name : new String[] {"recipient", "message"}) {
            Field f = field(Notification.class, name);
            Check.isTrue("field " + name + " is private final", f != null
                    && Modifier.isPrivate(f.getModifiers()) && Modifier.isFinal(f.getModifiers()));
        }
        for (String name : new String[] {"getChannel", "isValidRecipient", "getCost"}) {
            Method m = declared(Notification.class, name);
            Check.isTrue(name + "() is abstract", m != null && Modifier.isAbstract(m.getModifiers()));
        }
        Check.isTrue("getChannel() returns String", returnType(Notification.class, "getChannel") == String.class);
        Check.isTrue("isValidRecipient() returns boolean",
                returnType(Notification.class, "isValidRecipient") == boolean.class);
        Check.isTrue("getCost() returns double", returnType(Notification.class, "getCost") == double.class);
        Method send = declared(Notification.class, "send");
        Check.isTrue("send() is public final", send != null
                && Modifier.isPublic(send.getModifiers()) && Modifier.isFinal(send.getModifiers()));

        Check.isTrue("Schedulable is an interface", Schedulable.class.isInterface());
        Method schedule = declared(Schedulable.class, "schedule", String.class);
        Check.isTrue("Schedulable has String schedule(String)", schedule != null && schedule.getReturnType() == String.class);

        Check.isTrue("SmsNotification extends Notification", SmsNotification.class.getSuperclass() == Notification.class);
        Check.isTrue("EmailNotification extends Notification",
                EmailNotification.class.getSuperclass() == Notification.class);
        Check.isTrue("PushNotification extends Notification",
                PushNotification.class.getSuperclass() == Notification.class);
        Check.isTrue("SmsNotification is Schedulable", Schedulable.class.isAssignableFrom(SmsNotification.class));
        Check.isTrue("EmailNotification is Schedulable", Schedulable.class.isAssignableFrom(EmailNotification.class));
        Check.isFalse("PushNotification is NOT Schedulable", Schedulable.class.isAssignableFrom(PushNotification.class));
    }

    private static void sms() {
        Check.section("SmsNotification");
        Check.equal("channel is SMS", "SMS", new SmsNotification("0241234567", "Hi").getChannel());
        Check.isTrue("0241234567 is valid", new SmsNotification("0241234567", "Hi").isValidRecipient());
        String[] bad = {null, "", "024123456", "02412345678", "1241234567", "02412a4567", "+233241234567"};
        for (String phone : bad) {
            Check.isFalse("<" + phone + "> is invalid", new SmsNotification(phone, "Hi").isValidRecipient());
        }
        Check.near("0 characters = 0 SMS = GHS 0.00", 0.0, smsCost(0));
        Check.near("1 character = 1 SMS = GHS 0.05", 0.05, smsCost(1));
        Check.near("160 characters = 1 SMS = GHS 0.05", 0.05, smsCost(160));
        Check.near("161 characters = 2 SMS = GHS 0.10", 0.10, smsCost(161));
        Check.near("320 characters = 2 SMS = GHS 0.10", 0.10, smsCost(320));
        Check.near("321 characters = 3 SMS = GHS 0.15", 0.15, smsCost(321));
        Check.equal("schedule() confirms SMS, recipient and time",
                "SMS to 0241234567 scheduled for " + DATE, new SmsNotification("0241234567", "Hi").schedule(DATE));
    }

    private static void email() {
        Check.section("EmailNotification");
        Check.equal("channel is Email", "Email", new EmailNotification("a@b.com", "Hi").getChannel());
        String[] good = {"a@b.com", "ama.mensah@st.ug.edu.gh", "x@y.z"};
        for (String address : good) {
            Check.isTrue("<" + address + "> is valid", new EmailNotification(address, "Hi").isValidRecipient());
        }
        String[] bad = {null, "", "ama.mensah.st.ug.edu.gh", "ama@stugedu", "first.last@domain", "@"};
        for (String address : bad) {
            Check.isFalse("<" + address + "> is invalid", new EmailNotification(address, "Hi").isValidRecipient());
        }
        Check.near("email is free", 0.0, new EmailNotification("a@b.com", "x".repeat(500)).getCost());
        Check.equal("schedule() confirms Email, recipient and time",
                "Email to a@b.com scheduled for " + DATE, new EmailNotification("a@b.com", "Hi").schedule(DATE));
    }

    private static void push() {
        Check.section("PushNotification");
        Check.equal("channel is Push", "Push", new PushNotification("tok_12345678", "Hi").getChannel());
        Check.isTrue("tok_12345678 (exactly 12 characters) is valid",
                new PushNotification("tok_12345678", "Hi").isValidRecipient());
        Check.isTrue("tok_9f8e7d6c5b is valid", new PushNotification("tok_9f8e7d6c5b", "Hi").isValidRecipient());
        String[] bad = {null, "", "tok_1234567", "abc_12345678", "TOK_12345678", "12345678tok_"};
        for (String token : bad) {
            Check.isFalse("<" + token + "> is invalid", new PushNotification(token, "Hi").isValidRecipient());
        }
        Check.near("push is free", 0.0, new PushNotification("tok_12345678", "x".repeat(500)).getCost());
    }

    private static void send() {
        Check.section("send()");
        Check.equal("short message is shown in full with the cost",
                "SENT [SMS] to 0241234567: \"Hello class\" | Cost: GHS 0.05",
                new SmsNotification("0241234567", "Hello class").send());
        String thirty = "123456789012345678901234567890";
        Check.equal("exactly 30 characters: no ...",
                "SENT [Email] to a@b.com: \"" + thirty + "\" | Cost: GHS 0.00",
                new EmailNotification("a@b.com", thirty).send());
        Check.equal("31 characters: first 30 then ...",
                "SENT [Push] to tok_12345678: \"" + thirty + "...\" | Cost: GHS 0.00",
                new PushNotification("tok_12345678", thirty + "X").send());
        Check.near("SMS cost uses the full message, not the preview", 0.10,
                new SmsNotification("0241234567", "y".repeat(200)).getCost());
        String failed = new SmsNotification("24123", "Hi").send();
        Check.equal("invalid recipient returns a failure message",
                "FAILED [SMS] invalid recipient: 24123", failed);
        Check.notContains("failure message does not say SENT", failed, "SENT");
    }

    private static void service() {
        Check.section("NotificationService");
        Check.throwsException("add(null) is rejected", IllegalArgumentException.class,
                () -> new NotificationService().add(null));

        NotificationService empty = new NotificationService();
        double[] emptyTotal = new double[1];
        String emptyOutput = Check.captureOutput(() -> emptyTotal[0] = empty.sendAll());
        Check.near("empty service: sendAll() returns 0", 0.0, emptyTotal[0]);
        Check.equal("empty service: sendAll() prints nothing", "", emptyOutput);

        NotificationService service = new NotificationService();
        service.add(new SmsNotification("0241234567", "Short SMS"));                // 0.05
        service.add(new SmsNotification("0551234567", "z".repeat(200)));            // 0.10
        service.add(new EmailNotification("ama@st.ug.edu.gh", "Email"));            // 0.00
        service.add(new PushNotification("tok_9f8e7d6c5b", "Push"));                // 0.00
        service.add(new SmsNotification("12345", "w".repeat(500)));                 // invalid: not counted
        service.add(new EmailNotification("no-at-sign.com", "Bad email"));          // invalid
        service.add(new PushNotification("tok_1", "Bad push"));                     // invalid

        double[] total = new double[1];
        String sendOutput = Check.captureOutput(() -> total[0] = service.sendAll());
        Check.near("sendAll() returns the cost of valid notifications only (0.05 + 0.10)", 0.15, total[0]);
        Check.equal("sendAll() prints one line per notification", 7, sendOutput.strip().split("\\R").length);
        Check.equal("sendAll() prints 4 SENT lines", 4, count(sendOutput, "SENT ["));
        Check.equal("sendAll() prints 3 FAILED lines", 3, count(sendOutput, "FAILED ["));

        int[] scheduled = new int[1];
        String scheduleOutput = Check.captureOutput(() -> scheduled[0] = service.scheduleAll(DATE));
        Check.equal("scheduleAll() schedules only valid Schedulable ones (2 SMS + 1 email)", 3, scheduled[0]);
        Check.contains("SMS is scheduled", scheduleOutput, "SMS to 0241234567 scheduled for " + DATE);
        Check.contains("long SMS is scheduled", scheduleOutput, "SMS to 0551234567 scheduled for " + DATE);
        Check.contains("email is scheduled", scheduleOutput, "Email to ama@st.ug.edu.gh scheduled for " + DATE);
        Check.notContains("push is never scheduled", scheduleOutput, "tok_");
        Check.notContains("invalid SMS is not scheduled", scheduleOutput, "12345 scheduled");
        Check.notContains("invalid email is not scheduled", scheduleOutput, "no-at-sign.com");

        NotificationService custom = new NotificationService();
        custom.add(new Notification("anyone", "A brand-new channel") {
            @Override
            public String getChannel() {
                return "Pigeon";
            }

            @Override
            public boolean isValidRecipient() {
                return true;
            }

            @Override
            public double getCost() {
                return 1.25;
            }
        });
        double[] customTotal = new double[1];
        String customOutput = Check.captureOutput(() -> customTotal[0] = custom.sendAll());
        Check.near("the service works with a new Notification type it has never seen", 1.25, customTotal[0]);
        Check.contains("the new type is sent through the same final send()", customOutput, "SENT [Pigeon] to anyone");
    }

    private static void sourceRules(String folder) {
        Check.section("Source rules");
        String service = Check.readSource(folder, "NotificationService.java");
        for (String concrete : new String[] {"SmsNotification", "EmailNotification", "PushNotification"}) {
            Check.notContains("NotificationService does not depend on " + concrete, service, concrete);
        }
        Check.contains("NotificationService keeps a List<Notification>", service, "List<Notification>");

        Class<?>[] subclasses = {SmsNotification.class, EmailNotification.class, PushNotification.class};
        for (Class<?> type : subclasses) {
            String name = type.getSimpleName();
            String source = Check.readSource(folder, name + ".java");
            for (Method m : type.getDeclaredMethods()) {
                if (implementsOrOverrides(type, m)) {
                    String header = "public " + m.getReturnType().getSimpleName() + " " + m.getName() + "(";
                    Check.isTrue(name + "." + m.getName() + "() has @Override",
                            Check.hasOverrideAnnotation(source, header));
                }
            }
        }
    }

    // ----- helpers -----

    private static double smsCost(int length) {
        return new SmsNotification("0241234567", "a".repeat(length)).getCost();
    }

    private static int count(String text, String part) {
        int count = 0;
        int index = text.indexOf(part);
        while (index >= 0) {
            count++;
            index = text.indexOf(part, index + part.length());
        }
        return count;
    }

    private static boolean implementsOrOverrides(Class<?> type, Method m) {
        if (hasPublicMethod(type.getSuperclass(), m)) {
            return true;
        }
        for (Class<?> parent : type.getInterfaces()) {
            if (hasPublicMethod(parent, m)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPublicMethod(Class<?> type, Method m) {
        try {
            type.getMethod(m.getName(), m.getParameterTypes());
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

    private static Method declared(Class<?> type, String name, Class<?>... params) {
        try {
            return type.getDeclaredMethod(name, params);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Class<?> returnType(Class<?> type, String name) {
        Method m = declared(type, name);
        return m == null ? null : m.getReturnType();
    }
}
