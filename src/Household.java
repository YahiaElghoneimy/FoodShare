/** A household (family) donates small amounts of food. */
public class Household extends Donor {

    private static final long serialVersionUID = 1L;

    private int familySize;

    public Household(String name, String email, int familySize) throws InvalidInputException {
        super(name, email);
        setFamilySize(familySize);
    }

    public int getFamilySize() { return familySize; }

    public void setFamilySize(int familySize) throws InvalidInputException {
        if (familySize < 1 || familySize > 30)
            throw new InvalidInputException("Family size must be between 1 and 30.");
        this.familySize = familySize;
    }

    @Override public DonorType getDonorType() { return DonorType.HOUSEHOLD; }
    @Override public String getRole() { return getDonorType().toString(); }
    @Override public double getMaxDonationPerItem() { return 20; }

    @Override
    public String getDetails() {
        return "family of " + familySize + ", " + super.getDetails();
    }
}
