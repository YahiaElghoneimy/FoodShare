/** INHERITANCE + POLYMORPHISM: Canned food gives its own answers to the abstract methods. */
public class CannedFood extends FoodItem {

    private static final long serialVersionUID = 1L;

    public CannedFood(String name, double quantity, int days) throws InvalidInputException {
        super(name, quantity, days);
    }

    @Override public FoodCategory getCategory() { return FoodCategory.CANNED; }
    @Override public String getUnit() { return "cans"; }
    @Override public double getMealsPerUnit() { return 2; }
    @Override public int getMaxShelfDays() { return 1095; }   // 3 years
    @Override public String getStorageTip() { return "Keep in a cool, dry place."; }
}
