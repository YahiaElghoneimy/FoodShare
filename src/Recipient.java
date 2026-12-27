import java.util.ArrayList;

/**
 * ABSTRACTION + INHERITANCE: Recipient "is a" User, and School, Shelter and
 * Family are kinds of Recipient (User -> Recipient -> School).
 */
public abstract class Recipient extends User {

    private static final long serialVersionUID = 1L;

    private final ArrayList<String> receivedLog = new ArrayList<>();

    public Recipient(String name, String email) throws InvalidInputException {
        super(name, email);
    }

    /** The fixed category of this recipient. */
    public abstract RecipientType getRecipientType();

    /** Each type of recipient has a different limit per request (POLYMORPHISM). */
    public abstract double getRequestLimit();

    public void addReceived(String text) { receivedLog.add(text); }

    public ArrayList<String> getReceivedLog() { return receivedLog; }

    @Override
    public String getDetails() {
        return receivedLog.size() + " request(s) received";
    }
}
