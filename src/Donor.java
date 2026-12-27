import java.util.ArrayList;

/**
 * ABSTRACTION + INHERITANCE: Donor "is a" User, and Restaurant, Supermarket and
 * Household are kinds of Donor (a 3-level hierarchy: User -> Donor -> Restaurant).
 */
public abstract class Donor extends User {

    private static final long serialVersionUID = 1L;

    private final ArrayList<FoodItem> donatedItems = new ArrayList<>();

    public Donor(String name, String email) throws InvalidInputException {
        super(name, email);
    }

    public void addDonation(FoodItem item) {
        donatedItems.add(item);
    }

    public int getDonationCount() { return donatedItems.size(); }

    public double getTotalMealsDonated() {
        double total = 0;
        for (FoodItem item : donatedItems) total += item.getTotalMeals();
        return total;
    }

    /** The fixed category of this donor. */
    public abstract DonorType getDonorType();

    /** Each type of donor has a different limit (POLYMORPHISM). */
    public abstract double getMaxDonationPerItem();

    @Override
    public String getDetails() {
        return donatedItems.size() + " donation(s), about " + Math.round(getTotalMealsDonated()) + " meals";
    }
}
