/** Fixed categories of donor accounts. */
public enum DonorType {
    RESTAURANT("Restaurant"),
    SUPERMARKET("Supermarket"),
    HOUSEHOLD("Household");

    private final String label;

    DonorType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
