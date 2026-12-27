/** A school asks for food to feed its students. */
public class School extends Recipient {

    private static final long serialVersionUID = 1L;

    private int studentCount;

    public School(String name, String email, int studentCount) throws InvalidInputException {
        super(name, email);
        setStudentCount(studentCount);
    }

    public int getStudentCount() { return studentCount; }

    public void setStudentCount(int studentCount) throws InvalidInputException {
        if (studentCount < 1 || studentCount > 5000)
            throw new InvalidInputException("Number of students must be between 1 and 5000.");
        this.studentCount = studentCount;
    }

    @Override public RecipientType getRecipientType() { return RecipientType.SCHOOL; }
    @Override public String getRole() { return getRecipientType().toString(); }
    @Override public double getRequestLimit() { return studentCount * 0.5; }

    @Override
    public String getDetails() {
        return studentCount + " students, " + super.getDetails();
    }
}
