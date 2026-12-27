/** A shelter asks for food to feed the people who live there. */
public class Shelter extends Recipient {

    private static final long serialVersionUID = 1L;

    private int residentCount;

    public Shelter(String name, String email, int residentCount) throws InvalidInputException {
        super(name, email);
        setResidentCount(residentCount);
    }

    public int getResidentCount() { return residentCount; }

    public void setResidentCount(int residentCount) throws InvalidInputException {
        if (residentCount < 1 || residentCount > 1000)
            throw new InvalidInputException("Number of residents must be between 1 and 1000.");
        this.residentCount = residentCount;
    }

    @Override public RecipientType getRecipientType() { return RecipientType.SHELTER; }
    @Override public String getRole() { return getRecipientType().toString(); }
    @Override public double getRequestLimit() { return residentCount * 1.5; }

    @Override
    public String getDetails() {
        return residentCount + " residents, " + super.getDetails();
    }
}
