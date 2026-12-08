package lk.freshmart.builder;

/**
 * Hands out unique, readable order IDs: ORD-1001, ORD-1002, ...
 *
 * <p>One generator is shared by the whole application (in-memory storage,
 * so numbering restarts with the program).</p>
 */
public class K2703055OrderIdGenerator {

    /** The number of the first order. */
    public static final int FIRST_NUMBER = 1001;

    private int nextNumber = FIRST_NUMBER;

    /**
     * Returns the next unused order ID.
     *
     * @return an ID such as "ORD-1001"
     */
    public String nextId() {
        String id = "ORD-" + nextNumber;
        nextNumber++;
        return id;
    }
}
