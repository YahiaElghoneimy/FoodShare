/** A restaurant donates leftover or surplus food. */
public class Restaurant extends Donor {

    private static final long serialVersionUID = 1L;

    private String cuisineType;

    public Restaurant(String name, String email, String cuisineType) throws InvalidInputException {
        super(name, email);
        setCuisineType(cuisineType);
    }

    public String getCuisineType() { return cuisineType; }

    public void setCuisineType(String cuisineType) throws InvalidInputException {
        if (cuisineType == null || !cuisineType.trim().matches("[A-Za-z ]{2,}"))
            throw new InvalidInputException("Cuisine type must be at least 2 letters (example: Italian).");
        this.cuisineType = cuisineType.trim();
    }

    @Override public DonorType getDonorType() { return DonorType.RESTAURANT; }
    @Override public String getRole() { return getDonorType().toString(); }
    @Override public double getMaxDonationPerItem() { return 100; }

    @Override
    public String getDetails() {
        return cuisineType + " cuisine, " + super.getDetails();
    }
}
