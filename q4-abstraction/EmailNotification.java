/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 4: Abstraction (Student Notification Service)
 */

/** An email to an address. Email is free. */
public class EmailNotification extends Notification implements Schedulable {

    public EmailNotification(String recipient, String message) {
        super(recipient, message);
    }

    @Override
    public String getChannel() {
        return "Email";
    }

    /** A valid address contains an @ with a . somewhere after it. */
    @Override
    public boolean isValidRecipient() {
        String recipient = getRecipient();
        if (recipient == null) {
            return false;
        }
        int at = recipient.indexOf('@');
        return at >= 0 && recipient.indexOf('.', at + 1) >= 0;
    }

    @Override
    public double getCost() {
        return 0.0;
    }

    @Override
    public String schedule(String dateTime) {
        return "Email to " + getRecipient() + " scheduled for " + dateTime;
    }
}
