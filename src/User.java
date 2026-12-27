/**
 * ABSTRACTION: User is an abstract class. We never create a plain "User",
 * only a Donor or a Recipient.
 */
import java.io.Serializable;

public abstract class User implements Describable, Serializable {

    private static final long serialVersionUID = 1L;

    // ENCAPSULATION: private fields, accessed only through getters/setters
    private String name;
    private String email;

    public User(String name, String email) throws InvalidInputException {
        setName(name);
        setEmail(email);
    }

    public String getName() { return name; }

    public void setName(String name) throws InvalidInputException {
        if (name == null || !name.trim().matches("[A-Za-z ]{2,}"))
            throw new InvalidInputException("Name must be at least 2 letters (letters and spaces only).");
        this.name = name.trim();
    }

    public String getEmail() { return email; }

    public void setEmail(String email) throws InvalidInputException {
        if (email == null || !email.trim().matches("[\\w.+-]+@[\\w-]+\\.[A-Za-z]{2,}"))
            throw new InvalidInputException("Please enter a valid email (example: sara@mail.com).");
        this.email = email.trim().toLowerCase();
    }

    // Abstract methods: every subclass MUST provide its own version
    public abstract String getRole();

    // getDetails() comes from the Describable interface: Donor and Recipient must implement it

    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
}
