import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * ABSTRACTION: FoodItem describes any food but leaves some details to the
 * subclasses (unit, meals per unit, storage tip).
 */
public abstract class FoodItem implements Comparable<FoodItem>, Expirable, Describable, java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private static int nextId = 1;

    // ENCAPSULATION
    private final int id;
    private String name;
    private double quantity;
    private LocalDate expiryDate;

    public FoodItem(String name, double quantity, int daysUntilExpiry) throws InvalidInputException {
        setName(name);
        setQuantity(quantity);
        setExpiryDays(daysUntilExpiry);
        this.id = nextId++;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }

    public void setName(String name) throws InvalidInputException {
        if (name == null || !name.trim().matches("[A-Za-z0-9 ]{2,}"))
            throw new InvalidInputException("Food name must be at least 2 characters (letters, numbers, spaces).");
        this.name = name.trim();
    }

    public void setQuantity(double quantity) throws InvalidInputException {
        if (quantity <= 0)
            throw new InvalidInputException("Quantity must be greater than 0.");
        this.quantity = quantity;
    }

    public void setExpiryDays(int days) throws InvalidInputException {
        if (days < 1)
            throw new InvalidInputException("Days until expiry must be at least 1.");
        if (days > getMaxShelfDays())
            throw new InvalidInputException(getCategory() + " food cannot be donated with more than "
                    + getMaxShelfDays() + " days until expiry.");
        this.expiryDate = LocalDate.now().plusDays(days);
    }

    @Override
    public boolean isExpired() { return expiryDate.isBefore(LocalDate.now()); }

    @Override
    public int getDaysLeft() {
        return (int) ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    /** Comparable: food that expires sooner comes first, so it is given out first. */
    @Override
    public int compareTo(FoodItem other) {
        return this.expiryDate.compareTo(other.expiryDate);
    }

    @Override
    public String getDetails() {
        return getCategory() + ", " + getDaysLeft() + " day(s) left, about " + Math.round(getTotalMeals()) + " meals";
    }

    public boolean isAvailable() { return quantity > 0 && !isExpired(); }

    /** Takes food out of the stock. */
    public void take(double amount) throws OutOfStockException {
        if (amount > quantity)
            throw new OutOfStockException("Only " + quantity + " " + getUnit() + " of " + name + " left.");
        quantity -= amount;
    }

    public double getTotalMeals() { return quantity * getMealsPerUnit(); }

    // Each subclass decides these (POLYMORPHISM)
    public abstract FoodCategory getCategory();
    public abstract String getUnit();
    public abstract double getMealsPerUnit();
    public abstract int getMaxShelfDays();
    public abstract String getStorageTip();

    @Override
    public String toString() {
        return "#" + id + " " + name + " - " + quantity + " " + getUnit();
    }
}
