/** INTERFACE: anything that has an expiry date. */
public interface Expirable {
    boolean isExpired();

    int getDaysLeft();
}
