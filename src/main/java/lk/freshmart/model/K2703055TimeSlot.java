package lk.freshmart.model;

import java.time.LocalTime;

/**
 * Delivery time slots a customer can choose (assumption 7):
 * Morning 8am–12pm, Afternoon 12pm–4pm, Evening 4pm–8pm.
 */
public enum K2703055TimeSlot {

    MORNING("Morning", LocalTime.of(8, 0), LocalTime.of(12, 0)),
    AFTERNOON("Afternoon", LocalTime.of(12, 0), LocalTime.of(16, 0)),
    EVENING("Evening", LocalTime.of(16, 0), LocalTime.of(20, 0));

    private final String displayName;
    private final LocalTime start;
    private final LocalTime end;

    K2703055TimeSlot(String displayName, LocalTime start, LocalTime end) {
        this.displayName = displayName;
        this.start = start;
        this.end = end;
    }

    /**
     * Returns the slot name, e.g. "Morning".
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the time the slot starts.
     *
     * @return the start time
     */
    public LocalTime getStart() {
        return start;
    }

    /**
     * Returns the time the slot ends.
     *
     * @return the end time
     */
    public LocalTime getEnd() {
        return end;
    }

    /**
     * Returns the slot with its hours, e.g. "Morning (8am – 12pm)".
     *
     * @return the label shown on time-slot buttons and invoices
     */
    public String getLabel() {
        return displayName + " (" + getHoursText() + ")";
    }

    /**
     * Returns just the hours, e.g. "8am – 12pm".
     *
     * @return the slot's hours
     */
    public String getHoursText() {
        return hourText(start) + " – " + hourText(end);
    }

    /** Formats a whole hour as 8am / 12pm / 4pm. */
    private static String hourText(LocalTime time) {
        int hour = time.getHour();
        int twelveHour = hour % 12 == 0 ? 12 : hour % 12;
        return twelveHour + (hour < 12 ? "am" : "pm");
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
