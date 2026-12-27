/** Fresh food spoils fast, so it has a short shelf life and a different storage tip. */
public class FreshFood extends FoodItem {

    private static final long serialVersionUID = 1L;

    public FreshFood(String name, double quantity, int days) throws InvalidInputException {
        super(name, quantity, days);
    }

    @Override public FoodCategory getCategory() { return FoodCategory.FRESH; }
    @Override public String getUnit() { return "kg"; }
    @Override public double getMealsPerUnit() { return 4; }
    @Override public int getMaxShelfDays() { return 7; }
    @Override public String getStorageTip() { return "Keep refrigerated. Deliver quickly."; }
}
