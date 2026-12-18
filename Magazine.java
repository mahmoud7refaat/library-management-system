/**
 * A magazine. INHERITANCE: also a LibraryItem, but with its own fields and its own
 * late-fee rule, which is why the GUI gets a different answer for the same method call.
 */
public class Magazine extends LibraryItem {

    /** Magazines are shorter loans: 7 days. */
    public static final int LOAN_PERIOD_DAYS = 7;
    /** Each late day costs 1.00 EGP. */
    public static final double LATE_FEE_PER_DAY = 1.00;

    private String publisher;
    private int issueNumber;

    public Magazine(int id, String title, String publisher, int year, int issueNumber) {
        super(id, title, publisher, year);
        setPublisher(publisher);
        setIssueNumber(issueNumber);
    }

    @Override
    public String getType() {
        return "Magazine";
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    /** A magazine has no author field, so the parent's "author" row is labelled Publisher. */
    @Override
    public String getAuthorLabel() {
        return "Publisher";
    }

    /** A magazine charges 1.00 EGP for every day past the 7-day loan period. */
    @Override
    public double calculateLateFee(int daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        return daysLate * LATE_FEE_PER_DAY;
    }

    @Override
    public String getDetails() {
        return String.format("[Magazine #%d] %s (%d) | %s",
                getId(), getTitle(), getYear(), getShortStatus());
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        if (publisher == null || publisher.trim().isEmpty()) {
            throw new IllegalArgumentException("Publisher cannot be empty.");
        }
        this.publisher = publisher.trim();
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be greater than zero.");
        }
        this.issueNumber = issueNumber;
    }
}
