import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;

/** Manages all users and food stock, and saves the current state between runs. */
public class FoodBank implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Path DATA_FILE = Path.of("foodshare.ser");

    private final ArrayList<User> users = new ArrayList<>();
    private final ArrayList<FoodItem> stock = new ArrayList<>();

    /** Loads saved data, or starts with an empty bank when no save exists. */
    public static FoodBank load() {
        if (!Files.exists(DATA_FILE)) return new FoodBank();

        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(DATA_FILE))) {
            Object saved = input.readObject();
            if (saved instanceof FoodBank bank) return bank;
            throw new InvalidObjectException("Save file does not contain FoodBank data.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load " + DATA_FILE + ": " + e.getMessage());
            Path corruptFile = nextCorruptPath();
            try {
                Files.move(DATA_FILE, corruptFile);
                System.err.println("Moved the damaged save to " + corruptFile + ".");
            } catch (IOException moveError) {
                System.err.println("Could not preserve the damaged save: " + moveError.getMessage());
            }
            return new FoodBank();
        }
    }

    public void register(User user) throws InvalidInputException {
        if (user == null) throw new InvalidInputException("User is required.");
        for (User u : users)
            if (u.getEmail().equals(user.getEmail()))
                throw new InvalidInputException("This email is already registered.");
        users.add(user);
        save();
    }

    public ArrayList<User> getUsers() { return users; }

    public ArrayList<Donor> getDonors() {
        ArrayList<Donor> list = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Donor) list.add((Donor) u);
        }
        return list;
    }

    public ArrayList<Recipient> getRecipients() {
        ArrayList<Recipient> list = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Recipient) list.add((Recipient) u);
        }
        return list;
    }

    public void donate(Donor donor, FoodItem item) throws InvalidInputException {
        if (donor == null || item == null)
            throw new InvalidInputException("Please select a donor and food item.");
        if (item.getQuantity() > donor.getMaxDonationPerItem())
            throw new InvalidInputException(donor.getRole() + " can donate at most "
                    + donor.getMaxDonationPerItem() + " " + item.getUnit() + " of one item.");
        donor.addDonation(item);
        stock.add(item);
        save();
    }

    public ArrayList<FoodItem> getAvailableFood() {
        ArrayList<FoodItem> list = new ArrayList<>();
        for (FoodItem f : stock) {
            if (f.isAvailable()) list.add(f);
        }
        Collections.sort(list);
        return list;
    }

    public void request(Recipient recipient, FoodItem item, double amount)
            throws InvalidInputException, OutOfStockException {
        if (recipient == null || item == null)
            throw new InvalidInputException("Please select a recipient and a food item.");
        if (amount <= 0 || !Double.isFinite(amount))
            throw new InvalidInputException("Amount must be a finite number greater than 0.");
        if (!stock.contains(item) || !item.isAvailable())
            throw new InvalidInputException("This food is not available in the bank.");
        if (item.isExpired())
            throw new InvalidInputException("This food has expired.");
        if (amount > recipient.getRequestLimit())
            throw new InvalidInputException(recipient.getRole() + " limit is "
                    + recipient.getRequestLimit() + " per request.");
        item.take(amount);
        recipient.addReceived(amount + " " + item.getUnit() + " of " + item.getName());
        save();
    }

    public String buildReport() {
        double mealsAvailable = 0;
        for (FoodItem f : getAvailableFood()) mealsAvailable += f.getTotalMeals();
        StringBuilder sb = new StringBuilder();
        sb.append("=== FoodShare Report ===\n\n");
        sb.append("Donors: ").append(getDonors().size())
          .append("    Recipients: ").append(getRecipients().size()).append("\n");
        sb.append("Meals available now: ").append(Math.round(mealsAvailable)).append("\n\n");
        sb.append("--- People ---\n");
        for (User u : users)
            sb.append(u.getRole()).append(": ").append(u.getName()).append(" - ").append(u.getDetails()).append("\n");
        sb.append("\n--- Food in stock (earliest expiry first) ---\n");
        for (FoodItem f : getAvailableFood())
            sb.append(f).append(" - ").append(f.getDetails()).append("\n");
        sb.append("\n--- Food received by recipients ---\n");
        for (Recipient r : getRecipients())
            for (String line : r.getReceivedLog())
                sb.append(r.getName()).append(" received ").append(line).append("\n");
        return sb.toString();
    }

    /** Writes a complete snapshot to a sibling temp file, then replaces the save. */
    private void save() {
        Path tempFile = DATA_FILE.resolveSibling(DATA_FILE.getFileName() + ".tmp");
        try {
            try (ObjectOutputStream output = new ObjectOutputStream(
                    Files.newOutputStream(tempFile, StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE))) {
                output.writeObject(this);
            }
            try {
                Files.move(tempFile, DATA_FILE, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, DATA_FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException cleanupError) {
                System.err.println("Could not remove temporary save: " + cleanupError.getMessage());
            }
        }
    }

    private static Path nextCorruptPath() {
        Path first = DATA_FILE.resolveSibling(DATA_FILE.getFileName() + ".corrupt");
        if (!Files.exists(first)) return first;
        for (int i = 1; ; i++) {
            Path candidate = DATA_FILE.resolveSibling(DATA_FILE.getFileName() + ".corrupt." + i);
            if (!Files.exists(candidate)) return candidate;
        }
    }
}
