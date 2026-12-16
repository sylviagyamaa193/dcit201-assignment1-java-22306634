/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 4: Abstraction (Student Notification Service) - test program
 */

/**
 * Adds notifications of every type (including invalid recipients and an SMS longer than
 * 160 characters), sends them all, prints the total cost and schedules the ones that can be.
 */
public class NotificationTest {

    public static void main(String[] args) {
        System.out.println("=== Question 4: Student Notification Service (Abstraction) ===");

        String longMessage = "Dear student, the DCIT 201 mid-semester exam will take place on Friday at 9am "
                + "in the Great Hall. Please arrive 30 minutes early with your student ID card, "
                + "a pen and a calculator. Mobile phones are not allowed in the exam hall.";

        NotificationService service = new NotificationService();
        service.add(new SmsNotification("0241234567", "Your DCIT 201 assignment is due on Friday."));
        service.add(new SmsNotification("0551234567", longMessage));
        service.add(new EmailNotification("ama.mensah@st.ug.edu.gh", "Lecture notes for week 5 are now on Sakai."));
        service.add(new PushNotification("tok_9f8e7d6c5b", "Room change: DCIT 201 is now in JQB 19."));
        service.add(new SmsNotification("24123", "This SMS has an invalid phone number."));
        service.add(new EmailNotification("kofi.st.ug.edu.gh", "This email address has no @ sign."));
        service.add(new PushNotification("tok_123", "This device token is too short."));

        System.out.println("The long SMS has " + longMessage.length() + " characters (more than 160).");

        System.out.println();
        System.out.println("--- sendAll() ---");
        double totalCost = service.sendAll();
        System.out.printf("Total cost of valid notifications: GHS %.2f%n", totalCost);

        System.out.println();
        System.out.println("--- scheduleAll(\"2026-12-20 08:00\") (valid and Schedulable only) ---");
        int scheduled = service.scheduleAll("2026-12-20 08:00");
        System.out.println(scheduled + " notifications scheduled (push notifications are not Schedulable).");
    }
}
