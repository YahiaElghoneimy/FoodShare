/** A family asks for food for its own members. */
public class Family extends Recipient {

    private static final long serialVersionUID = 1L;

    private int familySize;

    public Family(String name, String email, int familySize) throws InvalidInputException {
        super(name, email);
        setFamilySize(familySize);
    }

    public int getFamilySize() { return familySize; }

    public void setFamilySize(int familySize) throws InvalidInputException {
        if (familySize < 1 || familySize > 30)
            throw new InvalidInputException("Family size must be between 1 and 30.");
        this.familySize = familySize;
    }

    @Override public RecipientType getRecipientType() { return RecipientType.FAMILY; }
    @Override public String getRole() { return getRecipientType().toString(); }
    @Override public double getRequestLimit() { return familySize * 2.0; }

    @Override
    public String getDetails() {
        return "family of " + familySize + ", " + super.getDetails();
    }
}
