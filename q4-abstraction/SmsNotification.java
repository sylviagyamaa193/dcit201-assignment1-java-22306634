/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 4: Abstraction (Student Notification Service)
 */

/** An SMS to a phone number. Costs GHS 0.05 for every 160 characters or part of 160. */
public class SmsNotification extends Notification implements Schedulable {

    private static final int CHARS_PER_SMS = 160;
    private static final double COST_PER_SMS = 0.05;

    public SmsNotification(String recipient, String message) {
        super(recipient, message);
    }

    @Override
    public String getChannel() {
        return "SMS";
    }

    /** A valid recipient is 10 digits starting with 0. */
    @Override
    public boolean isValidRecipient() {
        String recipient = getRecipient();
        return recipient != null && recipient.matches("0\\d{9}");
    }

    /** 1-160 characters = 1 SMS, 161-320 = 2 SMS, and so on. */
    @Override
    public double getCost() {
        int smsCount = (int) Math.ceil(getMessage().length() / (double) CHARS_PER_SMS);
        return smsCount * COST_PER_SMS;
    }

    @Override
    public String schedule(String dateTime) {
        return "SMS to " + getRecipient() + " scheduled for " + dateTime;
    }
}
