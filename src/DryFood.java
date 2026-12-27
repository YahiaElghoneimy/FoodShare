/** Dry food (rice, pasta, flour...) lasts long and gives many meals per kg. */
public class DryFood extends FoodItem {

    private static final long serialVersionUID = 1L;

    public DryFood(String name, double quantity, int days) throws InvalidInputException {
        super(name, quantity, days);
    }

    @Override public FoodCategory getCategory() { return FoodCategory.DRY; }
    @Override public String getUnit() { return "kg"; }
    @Override public double getMealsPerUnit() { return 10; }
    @Override public int getMaxShelfDays() { return 730;  }   // 2 years
    @Override public String getStorageTip() { return "Keep sealed and away from moisture."; }
}
