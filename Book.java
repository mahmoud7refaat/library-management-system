/**
 * A book. INHERITANCE: it is a LibraryItem, so it gets id/title/author/year and the
 * borrow/return state for free, and it adds its own fields (isbn, pages).
 */
public class Book extends LibraryItem {

    /** A book may be kept 14 days before a fee starts. */
    public static final int LOAN_PERIOD_DAYS = 14;
    /** Each late day costs 2.00 EGP. */
    public static final double LATE_FEE_PER_DAY = 2.00;

    private String isbn;
    private int pages;

    public Book(int id, String title, String author, int year, String isbn, int pages) {
        super(id, title, author, year);   // call the parent constructor first
        setIsbn(isbn);
        setPages(pages);
    }

    @Override
    public String getType() {
        return "Book";
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    /** A book charges a flat 2.00 EGP for every day past the 14-day loan period. */
    @Override
    public double calculateLateFee(int daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        return daysLate * LATE_FEE_PER_DAY;
    }

    @Override
    public String getDetails() {
        return String.format("[Book #%d] %s - %s (%d) | %s",
                getId(), getTitle(), getAuthor(), getYear(), getShortStatus());
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty.");
        }
        this.isbn = isbn.trim();
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        if (pages <= 0) {
            throw new IllegalArgumentException("Pages must be greater than zero.");
        }
        this.pages = pages;
    }
}
