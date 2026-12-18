import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Abstract parent class for everything the library lends out.
 *
 * ABSTRACTION   : this class declares WHAT every item must be able to do
 *                 (getDetails() and calculateLateFee(int daysLate)) without saying HOW.
 *                 You can never write "new LibraryItem()" - only a concrete subclass.
 * ENCAPSULATION : every field is private. The only way in or out is a getter or a setter,
 *                 and the setters reject bad values, so an object can never hold nonsense.
 */
public abstract class LibraryItem {

    private int id;
    private String title;
    private String author;
    private int year;

    // Loan state: every item can be borrowed, so it belongs to the parent class.
    private boolean borrowed;
    private String borrowedBy;
    private LocalDate borrowDate;

    protected LibraryItem(int id, String title, String author, int year) {
        this.id = id;
        setTitle(title);
        setAuthor(author);
        setYear(year);
    }

    // ------------------------------------------------------------------
    // Abstract behaviour: Book and Magazine each fill these in their own way.
    // ------------------------------------------------------------------

    /** One line describing the item; shown in the JList and in the details panel. */
    public abstract String getDetails();

    /** Late fee for the given number of late days. Each item type has its own rule. */
    public abstract double calculateLateFee(int daysLate);

    /** How many days a member may keep this item before a fee starts. */
    public abstract int getLoanPeriodDays();

    /** "Book" or "Magazine" - used in labels and messages. */
    public abstract String getType();

    /**
     * What to call the second field: a book has an author, a magazine has a publisher.
     * Overridden by Magazine, so the details panel labels the row correctly.
     */
    public String getAuthorLabel() {
        return "Author";
    }

    // ------------------------------------------------------------------
    // Shared behaviour, written once for all item types.
    // ------------------------------------------------------------------

    /**
     * How many days late the item would be if it came back on returnDate.
     * Returns 0 when the item is not borrowed or is still inside the loan period.
     */
    public int daysLate(LocalDate returnDate) {
        if (!borrowed || borrowDate == null || returnDate == null) {
            return 0;
        }
        long daysHeld = ChronoUnit.DAYS.between(borrowDate, returnDate);
        long late = daysHeld - getLoanPeriodDays();
        return late > 0 ? (int) late : 0;
    }

    /** The date the item is due back, or null when it is available. */
    public LocalDate getDueDate() {
        if (!borrowed || borrowDate == null) {
            return null;
        }
        return borrowDate.plusDays(getLoanPeriodDays());
    }

    /** Short version of the status, used in the one-line row of the JList. */
    public String getShortStatus() {
        return borrowed ? "Borrowed by " + borrowedBy : "Available";
    }

    public String getStatusText() {
        if (borrowed) {
            return "Borrowed by " + borrowedBy + " on " + borrowDate;
        }
        return "Available";
    }

    /** Marks the item as lent to memberName starting on date. */
    public void borrow(String memberName, LocalDate date) {
        if (borrowed) {
            throw new IllegalStateException(getType() + " \"" + title
                    + "\" is already borrowed by " + borrowedBy + ".");
        }
        if (memberName == null || memberName.trim().isEmpty()) {
            throw new IllegalArgumentException("Member name cannot be empty.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Borrow date cannot be null.");
        }
        this.borrowedBy = memberName.trim();
        this.borrowDate = date;
        this.borrowed = true;
    }

    /** Puts the item back on the shelf. */
    public void clearLoan() {
        this.borrowed = false;
        this.borrowedBy = null;
        this.borrowDate = null;
    }

    // ------------------------------------------------------------------
    // Getters and setters (encapsulation)
    // ------------------------------------------------------------------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        if (year < 1000 || year > LocalDate.now().getYear() + 1) {
            throw new IllegalArgumentException("Year must be between 1000 and "
                    + (LocalDate.now().getYear() + 1) + ".");
        }
        this.year = year;
    }

    public boolean isBorrowed() {
        return borrowed;
    }

    public String getBorrowedBy() {
        return borrowedBy;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
