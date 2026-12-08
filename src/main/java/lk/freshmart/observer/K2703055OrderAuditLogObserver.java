package lk.freshmart.observer;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lk.freshmart.model.K2703055Order;
import lk.freshmart.state.K2703055OrderStatus;

/**
 * OBSERVER pattern – a second "Concrete Observer": writes a time-stamped log
 * line for every status change of every order (shown on the admin Orders
 * screen).
 *
 * <p>It shows that one order can notify several independent observers:
 * neither this class nor the customer notifier knows about the other.</p>
 */
public class K2703055OrderAuditLogObserver implements K2703055OrderObserver {

    /** Format of the time stamp at the start of each log line. */
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<String> entries = new ArrayList<>();
    private final Clock clock;

    /**
     * Creates the observer.
     *
     * @param clock the clock used to time-stamp log lines
     */
    public K2703055OrderAuditLogObserver(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void onStatusChanged(K2703055Order order, K2703055OrderStatus oldStatus,
                                K2703055OrderStatus newStatus) {
        String change = oldStatus == null
                ? "placed by " + order.getCustomer().getFullName() + " (" + order.getCustomer().getNic() + ")"
                : oldStatus.getDisplayName() + " -> " + newStatus.getDisplayName();
        entries.add(LocalDateTime.now(clock).format(TIME_FORMAT) + "  " + order.getOrderId() + "  " + change);
    }

    /**
     * Returns every log line, oldest first.
     *
     * @return the log lines (read-only)
     */
    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
