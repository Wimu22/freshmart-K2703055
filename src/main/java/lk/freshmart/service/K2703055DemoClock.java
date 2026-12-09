package lk.freshmart.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * A clock that normally shows the real time, but can be "frozen" at a chosen
 * moment while the demo orders are created.
 *
 * <p>This lets {@link K2703055DemoOrders} create a believable history (an
 * order placed six days ago and delivered four days ago) through the real
 * Builder, State and Observer code, so every rule is still checked. After
 * loading, {@link #goLive()} switches back to the real time for good.</p>
 */
public class K2703055DemoClock extends Clock {

    private final Clock live;
    private Instant frozenAt;   // null = follow the real clock

    /**
     * Creates a clock that follows the given real clock.
     *
     * @param live the real clock, e.g. {@code Clock.systemDefaultZone()}
     */
    public K2703055DemoClock(Clock live) {
        this.live = live;
    }

    /**
     * Freezes the clock at a local date and time.
     *
     * @param time the moment to show until the next call
     */
    public void setTo(LocalDateTime time) {
        frozenAt = time.atZone(live.getZone()).toInstant();
    }

    /** Goes back to showing the real time. */
    public void goLive() {
        frozenAt = null;
    }

    /**
     * Tells whether the clock currently shows the real time.
     *
     * @return true if not frozen
     */
    public boolean isLive() {
        return frozenAt == null;
    }

    @Override
    public ZoneId getZone() {
        return live.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        K2703055DemoClock copy = new K2703055DemoClock(live.withZone(zone));
        copy.frozenAt = frozenAt;
        return copy;
    }

    @Override
    public Instant instant() {
        return frozenAt != null ? frozenAt : live.instant();
    }
}
