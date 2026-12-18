import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The service class: it owns the collection of items and the borrow/return rules.
 * POLYMORPHISM: the list is declared as List<LibraryItem>, so it holds Books and
 * Magazines side by side, and every call below goes through the abstract type.
 */
public class Library {

    private final List<LibraryItem> items = new ArrayList<>();
    private int nextId = 1;

    /** Creates and stores a new book, returning it so the GUI can select it. */
    public Book addBook(String title, String author, int year, String isbn, int pages) {
        Book book = new Book(nextId++, title, author, year, isbn, pages);
        items.add(book);
        return book;
    }

    /** Creates and stores a new magazine. */
    public Magazine addMagazine(String title, String publisher, int year, int issueNumber) {
        Magazine magazine = new Magazine(nextId++, title, publisher, year, issueNumber);
        items.add(magazine);
        return magazine;
    }

    /** Stores any LibraryItem subclass, known only through the abstract type. */
    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
        if (item.getId() >= nextId) {
            nextId = item.getId() + 1;
        }
    }

    /** Read-only view, so callers cannot add or remove items behind the library's back. */
    public List<LibraryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int size() {
        return items.size();
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /** Lends one item to a member. Throws when the item is already out. */
    public void borrowItem(LibraryItem item, String memberName, LocalDate date) {
        requireOwned(item);
        item.borrow(memberName, date);
    }

    /** Takes one item back and works out what the member owes. */
    public ReturnResult returnItem(LibraryItem item, LocalDate returnDate) {
        requireOwned(item);
        if (!item.isBorrowed()) {
            throw new IllegalStateException("\"" + item.getTitle() + "\" is not borrowed.");
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null.");
        }
        int daysHeld = (int) ChronoUnit.DAYS.between(item.getBorrowDate(), returnDate);
        int daysLate = item.daysLate(returnDate);              // shared logic from LibraryItem
        double fee = item.calculateLateFee(daysLate);          // polymorphic call
        ReturnResult result = new ReturnResult(item.getTitle(), daysHeld, daysLate, fee);
        item.clearLoan();
        return result;
    }

    /** How many items are currently out on loan. */
    public int countBorrowed() {
        int count = 0;
        for (LibraryItem item : items) {
            if (item.isBorrowed()) {
                count++;
            }
        }
        return count;
    }

    private void requireOwned(LibraryItem item) {
        if (item == null || !items.contains(item)) {
            throw new IllegalArgumentException("That item does not belong to this library.");
        }
    }
}
