/*
 * Name: Silvia Gyamaa Amoah
 * Student ID: 22306634
 * Question 4: Abstraction (Student Notification Service)
 */

/** Something that can be scheduled to go out later. Only some notification channels can do this. */
public interface Schedulable {

    /** Schedules the item for the given date and time and returns a confirmation message. */
    String schedule(String dateTime);
}
