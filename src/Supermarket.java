/** A supermarket donates large amounts of food close to its expiry date. */
public class Supermarket extends Donor {

    private static final long serialVersionUID = 1L;

    private String branchName;

    public Supermarket(String name, String email, String branchName) throws InvalidInputException {
        super(name, email);
        setBranchName(branchName);
    }

    public String getBranchName() { return branchName; }

    public void setBranchName(String branchName) throws InvalidInputException {
        if (branchName == null || !branchName.trim().matches("[A-Za-z0-9 ]{2,}"))
            throw new InvalidInputException("Branch name must be at least 2 characters (letters, numbers, spaces).");
        this.branchName = branchName.trim();
    }

    @Override public DonorType getDonorType() { return DonorType.SUPERMARKET; }
    @Override public String getRole() { return getDonorType().toString(); }
    @Override public double getMaxDonationPerItem() { return 500; }

    @Override
    public String getDetails() {
        return "branch " + branchName + ", " + super.getDetails();
    }
}
