/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 4: Abstraction (Student Notification Service)
 */

/**
 * The general idea of a notification. It holds what every notification has (a recipient
 * and a message) and the shared send() steps, but leaves the channel-specific parts
 * abstract for each subclass to fill in. It cannot be created with new on its own.
 */
public abstract class Notification {

    private static final int PREVIEW_LENGTH = 30;

    private final String recipient;
    private final String message;

    protected Notification(String recipient, String message) {
        this.recipient = recipient;
        this.message = message;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getMessage() {
        return message;
    }

    /** The channel name, e.g. "SMS". */
    public abstract String getChannel();

    /** True if the recipient is in the right format for this channel. */
    public abstract boolean isValidRecipient();

    /** What it costs to send this notification, in GHS. */
    public abstract double getCost();

    /**
     * The same steps for every channel; final so no subclass can change them.
     * Returns a failure message for an invalid recipient; otherwise the channel, recipient,
     * the first 30 characters of the message (plus ... if longer) and the cost.
     */
    public final String send() {
        if (!isValidRecipient()) {
            return "FAILED [" + getChannel() + "] invalid recipient: " + recipient;
        }
        String preview = message;
        if (message.length() > PREVIEW_LENGTH) {
            preview = message.substring(0, PREVIEW_LENGTH) + "...";
        }
        return String.format("SENT [%s] to %s: \"%s\" | Cost: GHS %.2f", getChannel(), recipient, preview, getCost());
    }
}
