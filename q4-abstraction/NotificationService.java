/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 4: Abstraction (Student Notification Service)
 */

import java.util.ArrayList;
import java.util.List;

/**
 * Sends and schedules notifications. It only knows about the general Notification type
 * and the Schedulable interface, never about how SMS, email or push work.
 */
public class NotificationService {

    private final List<Notification> notifications = new ArrayList<>();

    /** Adds a notification to the list. A null notification is rejected straight away. */
    public void add(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("Cannot add a null notification");
        }
        notifications.add(notification);
    }

    /** Prints the result of sending each notification and returns the total cost of the valid ones. */
    public double sendAll() {
        double totalCost = 0;
        for (Notification notification : notifications) {
            System.out.println(notification.send());
            if (notification.isValidRecipient()) {
                totalCost += notification.getCost();
            }
        }
        return totalCost;
    }

    /**
     * Schedules only the valid notifications that are Schedulable, prints each confirmation,
     * and returns how many were scheduled.
     */
    public int scheduleAll(String dateTime) {
        int scheduled = 0;
        for (Notification notification : notifications) {
            if (notification.isValidRecipient() && notification instanceof Schedulable schedulable) {
                System.out.println(schedulable.schedule(dateTime));
                scheduled++;
            }
        }
        return scheduled;
    }
}
