/** ENUM: a fixed list of food categories. Each value has a display name. */
public enum FoodCategory {
    CANNED("Canned"),
    FRESH("Fresh"),
    DRY("Dry");

    private final String label;

    FoodCategory(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
