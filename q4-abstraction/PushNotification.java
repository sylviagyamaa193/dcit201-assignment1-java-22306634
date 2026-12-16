/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 4: Abstraction (Student Notification Service)
 */

/** An app push notification to a device token. Free, and NOT Schedulable. */
public class PushNotification extends Notification {

    private static final String TOKEN_PREFIX = "tok_";
    private static final int MIN_TOKEN_LENGTH = 12;

    public PushNotification(String recipient, String message) {
        super(recipient, message);
    }

    @Override
    public String getChannel() {
        return "Push";
    }

    /** A valid device token starts with tok_ and is at least 12 characters long. */
    @Override
    public boolean isValidRecipient() {
        String recipient = getRecipient();
        return recipient != null && recipient.startsWith(TOKEN_PREFIX) && recipient.length() >= MIN_TOKEN_LENGTH;
    }

    @Override
    public double getCost() {
        return 0.0;
    }
}
