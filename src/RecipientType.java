/** Fixed categories of recipient accounts. */
public enum RecipientType {
    SCHOOL("School"),
    SHELTER("Shelter"),
    FAMILY("Family");

    private final String label;

    RecipientType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
